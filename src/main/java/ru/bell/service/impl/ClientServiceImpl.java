package ru.bell.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.ClientCriteria;
import ru.bell.dto.ClientDto;
import ru.bell.dto.ClientDtoCreate;
import ru.bell.entity.Client;
import ru.bell.mapper.ClientMapper;
import ru.bell.repository.ClientRepository;
import ru.bell.service.ClientService;
import ru.bell.specification.ClientSpecification;

import java.util.List;

@Service
public class ClientServiceImpl implements ClientService {

    @Value("${message-queue}")
    private String messageQueue;

    private static final Logger logger = LoggerFactory.getLogger(ClientServiceImpl.class);

    private final ClientMapper clientMapper;
    private final ClientRepository clientRepository;
    private final ru.bell.rabbitmq.producer.ClientMessageProducer clientMessageProducerRabbitMQ;
    private final ru.bell.kafka.producer.ClientMessageProducer clientMessageProducerKafka;

    @Autowired
    public ClientServiceImpl(ClientMapper clientMapper, ClientRepository clientRepository,
                             ru.bell.rabbitmq.producer.ClientMessageProducer clientMessageProducerRabbitMQ,
                             ru.bell.kafka.producer.ClientMessageProducer clientMessageProducerKafka) {
        this.clientMapper = clientMapper;
        this.clientRepository = clientRepository;
        this.clientMessageProducerRabbitMQ = clientMessageProducerRabbitMQ;
        this.clientMessageProducerKafka = clientMessageProducerKafka;
    }

    @Override
    @Transactional
    public void addNewClient(ClientDtoCreate clientDtoCreate) {
        Client clientNew = clientMapper.clientDtoCreateToClient(clientDtoCreate);
        switch (messageQueue) {
            case("rabbitmq"):
                clientMessageProducerRabbitMQ.sendClient(clientNew, "client.routing.key");
                break;
            case("kafka"):
                clientMessageProducerKafka.sendMessage(clientNew);
                break;
            default:
                clientMessageProducerRabbitMQ.sendClient(clientNew, "client.routing.key");
                break;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> getClientList() {
        List<Client> clientList = clientRepository.findAll();
        logger.info("Получен список клиентов");
        return clientMapper.clientListToClientDtoList(clientList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> getClientByCriteria(ClientCriteria clientCriteria) {
        ClientSpecification clientSpecification = new ClientSpecification(clientCriteria);
        List<Client> clientList = clientRepository.findAll(clientSpecification);
        logger.info("Получены клиенты по критерию");
        return clientMapper.clientListToClientDtoList(clientList);
    }

    @Override
    @Transactional
    public void deleteClient(ClientCriteria clientCriteria) {
        switch (messageQueue) {
            case("rabbitmq"):
                clientMessageProducerRabbitMQ.sendClientCriteria(clientCriteria, "client.routing.key");
                break;
            case("kafka"):
                clientMessageProducerKafka.sendMessage(clientCriteria);
                break;
            default:
                clientMessageProducerRabbitMQ.sendClientCriteria(clientCriteria, "client.routing.key");
                break;
        }
    }
}
