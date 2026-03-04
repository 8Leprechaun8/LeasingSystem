package ru.bell.rabbitmq.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.LeasingContractDto;
import ru.bell.entity.*;
import ru.bell.exception.LeasingContractFoundException;
import ru.bell.file.FileManagerLeasingContract;
import ru.bell.mapper.LeasingContractMapper;
import ru.bell.repository.CarRepository;
import ru.bell.repository.LeasingContractRepository;
import ru.bell.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component("leasingContractMessageHandlerRabbitMQ")
@RabbitListener(queues = "contract.queue")
public class LeasingContractMessageHandler {

    private static final Logger logger = LoggerFactory.getLogger(LeasingContractMessageHandler.class);

    private final LeasingContractRepository leasingContractRepository;
    private final PaymentRepository paymentRepository;
    private final CarRepository carRepository;
    private final LeasingContractMapper leasingContractMapper;
    private final FileManagerLeasingContract fileManagerLeasingContract;

    @Autowired
    public LeasingContractMessageHandler(LeasingContractRepository leasingContractRepository,
                                         PaymentRepository paymentRepository,
                                         CarRepository carRepository,
                                         LeasingContractMapper leasingContractMapper,
                                         FileManagerLeasingContract fileManagerLeasingContract) {
        this.leasingContractRepository = leasingContractRepository;
        this.paymentRepository = paymentRepository;
        this.carRepository = carRepository;
        this.leasingContractMapper = leasingContractMapper;
        this.fileManagerLeasingContract = fileManagerLeasingContract;
    }

    @RabbitHandler
    @Transactional
    public void handleLeasingContract(LeasingContract leasingContract) throws LeasingContractFoundException {
        logger.info("Получен контракт: " + leasingContract);
        leasingContract = leasingContractRepository.save(leasingContract);
        logger.info("Сохранен контракт");
        //Сформировать и сохранить платежи
        List<Payment> paymentList = new ArrayList<>();
        BigDecimal sumPerMonth = leasingContract.calculatePaymentPerMonth();
        for (int i = 0; i < leasingContract.getPeriodInMonths(); ++i) {
            PaymentKey paymentKey = new PaymentKey((i + 1), leasingContract.getNumber());
            Payment payment = new Payment(paymentKey, sumPerMonth, PaymentStatus.NOT_PAID);
            payment.setLeasingContract(leasingContract);
            paymentRepository.save(payment);
            paymentList.add(payment);
        }
        leasingContract.setPaymentList(paymentList);
        logger.info("Сохранены платежи");
        //Изменить статус автомобиля
        carRepository.changeCarStatus(leasingContract.getCar().getVin(), CarStatus.IN_LEASING);
        logger.info("Изменен статус автомобиля");
        //Запись в файл
        LeasingContractDto result = leasingContractMapper.leasingContractToLeasingContractDto(leasingContract);
        fileManagerLeasingContract.addContract(result);
        logger.info("Создан новый файл");
    }

    @RabbitHandler
    @Transactional
    public void handleIdForClosingLeasingContract(Integer id) throws LeasingContractFoundException {
        LeasingContract leasingContract = leasingContractRepository.findByNumber(id);
        Car car = leasingContract.getCar();
        car.setCarStatus(CarStatus.AVAILABLE);
        carRepository.save(car);
        logger.info("Изменен статус автомобиля");
        leasingContractRepository.closeContract(id);
        logger.info("Закрыт контракт");
        //Запись в файл
        leasingContract.setLeasingContractStatus(LeasingContractStatus.CLOSED);
        LeasingContractDto leasingContractDto = leasingContractMapper.leasingContractToLeasingContractDto(leasingContract);
        fileManagerLeasingContract.changeContract(leasingContractDto);
        logger.info("Добавлены изменения в файл");
    }

    @RabbitHandler(isDefault = true)
    public void handleUnknown(Object unknown) {
        logger.error("Получен неизвестный тип сообщения: " + unknown.getClass().getName());
    }
}
