package ru.bell.kafka.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service("paymentMessageProducerKafka")
public class PaymentMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(PaymentMessageProducer.class);

    @Autowired
    public KafkaTemplate<String, Object> kafkaTemplate;

    public void sendMessage(Object message) {
        kafkaTemplate.send("payments", message);
        logger.info("Sent: " + message);
    }
}
