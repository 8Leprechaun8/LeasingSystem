package ru.bell.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.bell.entity.Payment;

@Service("paymentMessageProducerRabbitMQ")
public class PaymentMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentMessageProducer.class);

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public PaymentMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendPayment(Payment payment, String routingKey) {
        rabbitTemplate.convertAndSend("leasing.exchange", routingKey, payment);
        logger.info("Sent: " + payment);
    }
}
