package ru.bell.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.LeasingContractDto;
import ru.bell.dto.LeasingContractDtoCreate;
import ru.bell.entity.*;
import ru.bell.exception.CarNotFoundException;
import ru.bell.exception.ClientNotFoundException;
import ru.bell.file.FileManagerLeasingContract;
import ru.bell.mapper.LeasingContractMapper;
import ru.bell.repository.CarRepository;
import ru.bell.repository.ClientRepository;
import ru.bell.repository.LeasingContractRepository;
import ru.bell.repository.PaymentRepository;
import ru.bell.service.LeasingContractService;

import java.util.List;
import java.util.Optional;

@Service
public class LeasingContractServiceImpl implements LeasingContractService {

    @Value("${message-queue}")
    private String messageQueue;

    private static final Logger logger = LoggerFactory.getLogger(LeasingContractServiceImpl.class);

    private final LeasingContractMapper leasingContractMapper;
    private final LeasingContractRepository leasingContractRepository;
    private final CarRepository carRepository;
    private final ClientRepository clientRepository;
    private final FileManagerLeasingContract fileManagerLeasingContract;
    private final PaymentRepository paymentRepository;
    private final ru.bell.rabbitmq.producer.LeasingContractMessageProducer leasingContractMessageProducerRabbitMQ;
    private final ru.bell.kafka.producer.LeasingContractMessageProducer leasingContractMessageProducerKafka;

    @Autowired
    public LeasingContractServiceImpl(LeasingContractMapper leasingContractMapper,
                                      LeasingContractRepository leasingContractRepository,
                                      CarRepository carRepository,
                                      ClientRepository clientRepository,
                                      FileManagerLeasingContract fileManagerLeasingContract,
                                      PaymentRepository paymentRepository,
                                      ru.bell.rabbitmq.producer.LeasingContractMessageProducer leasingContractMessageProducerRabbitMQ,
                                      ru.bell.kafka.producer.LeasingContractMessageProducer leasingContractMessageProducerKafka) {
        this.leasingContractMapper = leasingContractMapper;
        this.leasingContractRepository = leasingContractRepository;
        this.carRepository = carRepository;
        this.clientRepository = clientRepository;
        this.fileManagerLeasingContract = fileManagerLeasingContract;
        this.paymentRepository = paymentRepository;
        this.leasingContractMessageProducerRabbitMQ = leasingContractMessageProducerRabbitMQ;
        this.leasingContractMessageProducerKafka = leasingContractMessageProducerKafka;
    }

    @Override
    @Transactional
    public void addLeasingContract(LeasingContractDtoCreate leasingContractDtoCreate) throws
            ClientNotFoundException, CarNotFoundException {
        //Сформировать и сохранить контракт
        LeasingContract leasingContract = leasingContractMapper
                .leasingContractDtoCreateToLeasingContract(leasingContractDtoCreate);
        Optional<Car> carOptional = carRepository.findById(leasingContract.getCar().getVin());
        if (!carOptional.isPresent() || carOptional.get().getCarStatus().equals(CarStatus.IN_LEASING)) {
            logger.error("Автомобиль не найден");
            throw new CarNotFoundException("Автомобиль не найден");
        }
        Optional<Client> clientOptional = clientRepository.findById(leasingContract.getClient().getId());
        if (!clientOptional.isPresent()) {
            logger.error("Клиент не найден");
            throw new ClientNotFoundException("Клиент не найден");
        }
        Car car = carOptional.get();
        car.setCarStatus(CarStatus.IN_LEASING);
        leasingContract.setCar(car);
        leasingContract.setClient(clientOptional.get());
        leasingContract.setSum(leasingContract.calculatePaymentPerMonth());
        switch (messageQueue) {
            case("rabbitmq"):
                leasingContractMessageProducerRabbitMQ.sendLeasingContract(leasingContract, "contract.routing.key");
                break;
            case("kafka"):
                leasingContractMessageProducerKafka.sendMessage(leasingContract);
                break;
            default:
                leasingContractMessageProducerRabbitMQ.sendLeasingContract(leasingContract, "contract.routing.key");
                break;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public LeasingContractDto getLeasingContractById(Integer id) {
        LeasingContract leasingContract = leasingContractRepository.findByNumber(id);
        if (leasingContract != null) {
            if (leasingContract.getLeasingContractStatus().equals(LeasingContractStatus.CLOSED)) {
                logger.info("Контракт №" + id + " находится в статусе \"Закрыт\"");
                return null;
            }
        }
        logger.info("Получены контракты");
        return leasingContractMapper.leasingContractToLeasingContractDto(leasingContract);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeasingContractDto> getAllByClientNumber(Integer numberOfClient) {
        List<LeasingContract> leasingContractList = leasingContractRepository.findAllByClientNumber(numberOfClient);
        logger.info("Получены все контракты для клиента №" + numberOfClient);
        return leasingContractMapper.leasingContractListToLeasingContractDtoList(leasingContractList);
    }

    @Override
    @Transactional
    public void closeContract(Integer id) {
        switch (messageQueue) {
            case("rabbitmq"):
                leasingContractMessageProducerRabbitMQ.sendIdForClosingLeasingContract(id, "contract.routing.key");
                break;
            case("kafka"):
                leasingContractMessageProducerKafka.sendMessage(id);
                break;
            default:
                leasingContractMessageProducerRabbitMQ.sendIdForClosingLeasingContract(id, "contract.routing.key");
                break;
        }
    }
}
