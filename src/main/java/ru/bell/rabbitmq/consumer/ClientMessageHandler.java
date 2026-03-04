package ru.bell.rabbitmq.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.ClientCriteria;
import ru.bell.entity.Client;
import ru.bell.repository.ClientRepository;
import ru.bell.specification.ClientSpecification;

@Component("clientMessageHandlerRabbitMQ")
@RabbitListener(queues = "client.queue")
public class ClientMessageHandler {

    private static final Logger logger = LoggerFactory.getLogger(ClientMessageHandler.class);

    private ClientRepository clientRepository;

    @Autowired
    public ClientMessageHandler(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @RabbitHandler
    @Transactional
    public void handleClient(Client client) {
        logger.info("Получен клиент: " + client.getId());
        clientRepository.save(client);
        logger.info("Сохранен клиент");
    }

    @RabbitHandler
    @Transactional
    public void handleClientCriteria(ClientCriteria clientCriteria) {
        logger.info("Получен критерий на удаление клиента: " + clientCriteria);
        ClientSpecification clientSpecification = new ClientSpecification(clientCriteria);
        clientRepository.delete(clientSpecification);
        logger.info("Удалены клиенты по критерию");
    }

    @RabbitHandler(isDefault = true)
    public void handleUnknown(Object unknown) {
        logger.error("Получен неизвестный тип сообщения: " + unknown.getClass().getName());
    }
}
