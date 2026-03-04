package ru.bell.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.bell.dto.ClientCriteria;
import ru.bell.entity.Client;

@Service("clientMessageProducerRabbitMQ")
public class ClientMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(ClientMessageProducer.class);

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public ClientMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendClient(Client client, String routingKey) {
        rabbitTemplate.convertAndSend("leasing.exchange", routingKey, client);
        logger.info("Sent: " + client);
    }

    public void sendClientCriteria(ClientCriteria clientCriteria, String routingKey) {
        rabbitTemplate.convertAndSend("leasing.exchange", routingKey, clientCriteria);
        logger.info("Sent: " + clientCriteria);
    }
}
