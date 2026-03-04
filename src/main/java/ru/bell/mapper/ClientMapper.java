package ru.bell.mapper;

import ru.bell.dto.ClientDto;
import ru.bell.dto.ClientDtoCreate;
import ru.bell.entity.Client;

import java.util.List;

public interface ClientMapper {

    ClientDto clientToClientDto(Client client);

    Client clientDtoToClient(ClientDto clientDto);

    Client clientDtoCreateToClient(ClientDtoCreate clientDtoCreate);

    List<ClientDto> clientListToClientDtoList(List<Client> clientList);

    List<Client> clientDtoListToClientList(List<ClientDto> clientDtoList);

    List<Client> clientDtoCreateListToClientList(List<ClientDtoCreate> clientDtoCreateList);
}
