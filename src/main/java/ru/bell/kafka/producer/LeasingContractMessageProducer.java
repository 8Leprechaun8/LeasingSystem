package ru.bell.kafka.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service("leasingContractMessageProducerKafka")
public class LeasingContractMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(LeasingContractMessageProducer.class);

    @Autowired
    public KafkaTemplate<String, Object> kafkaTemplate;

    public void sendMessage(Object message) {
        kafkaTemplate.send("contracts", message);
        logger.info("Sent: " + message);
    }
}
