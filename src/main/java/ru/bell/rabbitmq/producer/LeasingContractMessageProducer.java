package ru.bell.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.bell.entity.LeasingContract;

@Service("leasingContractMessageProducerRabbitMQ")
public class LeasingContractMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(LeasingContractMessageProducer.class);

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public LeasingContractMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendLeasingContract(LeasingContract leasingContract, String routingKey) {
        rabbitTemplate.convertAndSend("leasing.exchange", routingKey, leasingContract);
        logger.info("Sent: " + leasingContract);
    }

    public void sendIdForClosingLeasingContract(Integer id, String routingKey) {
        rabbitTemplate.convertAndSend("leasing.exchange", routingKey, id);
        logger.info("Sent: " + id);
    }
}
