package ru.bell.service;

import ru.bell.dto.ClientCriteria;
import ru.bell.dto.ClientDto;
import ru.bell.dto.ClientDtoCreate;

import java.util.List;

public interface ClientService {

    void addNewClient(ClientDtoCreate clientDtoCreate);

    List<ClientDto> getClientList();

    List<ClientDto> getClientByCriteria(ClientCriteria clientCriteria);

    void deleteClient(ClientCriteria clientCriteria);
}
