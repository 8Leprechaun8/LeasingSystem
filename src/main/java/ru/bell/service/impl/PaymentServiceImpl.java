package ru.bell.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.PaymentDto;
import ru.bell.entity.*;
import ru.bell.exception.IncorrectPaymentSumException;
import ru.bell.exception.LeasingContractFoundException;
import ru.bell.mapper.PaymentMapper;
import ru.bell.repository.PaymentRepository;
import ru.bell.service.PaymentService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Value("${message-queue}")
    private String messageQueue;

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentMapper paymentMapper;
    private final PaymentRepository paymentRepository;
    private final ru.bell.rabbitmq.producer.PaymentMessageProducer paymentMessageProducerRabbitMQ;
    private final ru.bell.kafka.producer.PaymentMessageProducer paymentMessageProducerKafka;

    @Autowired
    public PaymentServiceImpl(PaymentMapper paymentMapper,
                              PaymentRepository paymentRepository,
                              ru.bell.rabbitmq.producer.PaymentMessageProducer paymentMessageProducerRabbitMQ,
                              ru.bell.kafka.producer.PaymentMessageProducer paymentMessageProducerKafka) {
        this.paymentMapper = paymentMapper;
        this.paymentRepository = paymentRepository;
        this.paymentMessageProducerRabbitMQ = paymentMessageProducerRabbitMQ;
        this.paymentMessageProducerKafka = paymentMessageProducerKafka;
    }

    @Override
    @Transactional
    public void addPaymentForLeasingContract(Integer numberOfLeasingContract, Integer numberOfPayment,
                                                   BigDecimal sumOfMoney) throws IncorrectPaymentSumException, LeasingContractFoundException {
        PaymentKey paymentKey = new PaymentKey(numberOfPayment, numberOfLeasingContract);
        Optional<Payment> optionalPayment = paymentRepository.findById(paymentKey);
        if (optionalPayment.isPresent()) {
            if (!sumOfMoney.equals(optionalPayment.get().getSum())) {
                logger.info("Неверная сумма");
                throw new IncorrectPaymentSumException("Неверная сумма");
            }
        }
        Payment paymentForSending = new Payment();
        paymentForSending.setLeasingContractNumber(numberOfLeasingContract);
        paymentForSending.setNumber(numberOfPayment);
        paymentForSending.setSum(sumOfMoney);
        switch (messageQueue) {
            case("rabbitmq"):
                paymentMessageProducerRabbitMQ.sendPayment(paymentForSending, "payment.routing.key");
                break;
            case("kafka"):
                paymentMessageProducerKafka.sendMessage(paymentForSending);
                break;
            default:
                paymentMessageProducerRabbitMQ.sendPayment(paymentForSending, "payment.routing.key");
                break;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentDto> getAllPaymentsForLeasingContract(Integer numberOfLeasingContract) {
        List<Payment> paymentList = paymentRepository.findAllByLeasingContractNumber(numberOfLeasingContract);
        logger.info("Получены все платежи по контракту №" + numberOfLeasingContract);
        return paymentMapper.paymentListToPaymentDtoList(paymentList);
    }
}
