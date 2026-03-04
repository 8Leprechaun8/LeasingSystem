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

@Component("paymentMessageHandlerRabbitMQ")
@RabbitListener(queues = "payment.queue")
public class PaymentMessageHandler {

    private static final Logger logger = LoggerFactory.getLogger(PaymentMessageHandler.class);

    private final PaymentRepository paymentRepository;
    private final LeasingContractRepository leasingContractRepository;
    private final CarRepository carRepository;
    private final FileManagerLeasingContract fileManagerLeasingContract;
    private final LeasingContractMapper leasingContractMapper;

    @Autowired
    public PaymentMessageHandler(PaymentRepository paymentRepository,
                                 LeasingContractRepository leasingContractRepository,
                                 CarRepository carRepository,
                                 FileManagerLeasingContract fileManagerLeasingContract,
                                 LeasingContractMapper leasingContractMapper) {
        this.paymentRepository = paymentRepository;
        this.leasingContractRepository = leasingContractRepository;
        this.carRepository = carRepository;
        this.fileManagerLeasingContract = fileManagerLeasingContract;
        this.leasingContractMapper = leasingContractMapper;
    }

    @RabbitHandler
    @Transactional
    public void handlePayment(Payment payment) throws LeasingContractFoundException {
        Integer numberOfLeasingContract = payment.getLeasingContractNumber();
        Integer numberOfPayment = payment.getNumber();
        BigDecimal sumOfMoney = payment.getSum();
        paymentRepository.saveByNumberOfLeasingContractAndNumberOfPayment(
                numberOfLeasingContract, numberOfPayment, sumOfMoney);
        logger.info("Изменен статус платежа");
        LeasingContract leasingContract = leasingContractRepository.findByNumber(numberOfLeasingContract);
        Integer notPaidCount = paymentRepository.getCountOfNotPaidPaymentsForLeasingContractNumber(numberOfLeasingContract);
        if (notPaidCount.equals(0)) {
            Car car = leasingContract.getCar();
            car.setCarStatus(CarStatus.AVAILABLE);
            carRepository.save(car);
            logger.info("Изменен статус автомобиля");
            leasingContract.setLeasingContractStatus(LeasingContractStatus.CLOSED);
            leasingContractRepository.save(leasingContract);
            logger.info("Изменен статус контракта");
        }
        //Запись в файл
        leasingContract.getPaymentList().forEach(p -> {
            if (p.getLeasingContractNumber().equals(numberOfLeasingContract) && p.getNumber().equals(numberOfPayment)) {
                p.setPaymentStatus(PaymentStatus.PAID);
            }
        });
        LeasingContractDto leasingContractDto = leasingContractMapper.leasingContractToLeasingContractDto(leasingContract);
        fileManagerLeasingContract.changeContract(leasingContractDto);
        logger.info("Добавлены изменения в файл");
    }

    @RabbitHandler(isDefault = true)
    public void handleUnknown(Object unknown) {
        logger.error("Получен неизвестный тип сообщения: " + unknown.getClass().getName());
    }
}
