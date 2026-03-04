package ru.bell.mapper.impl;

import org.springframework.stereotype.Component;
import ru.bell.dto.ClientDto;
import ru.bell.dto.ClientDtoCreate;
import ru.bell.entity.Client;
import ru.bell.mapper.ClientMapper;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ClientMapperImpl implements ClientMapper {

    public ClientMapperImpl() {
    }

    @Override
    public ClientDto clientToClientDto(Client client) {
        if (client == null) {
            return null;
        }
        ClientDto clientDto = new ClientDto();
        clientDto.setId(client.getId());
        clientDto.setFio(client.getFio());
        clientDto.setPassport(client.getPassport());
        clientDto.setPhone(client.getPhone());
        return clientDto;
    }

    @Override
    public Client clientDtoToClient(ClientDto clientDto) {
        if (clientDto == null) {
            return null;
        }
        Client client = new Client();
        client.setId(clientDto.getId());
        client.setFio(clientDto.getFio());
        client.setPassport(clientDto.getPassport());
        client.setPhone(clientDto.getPhone());
        return client;
    }

    @Override
    public Client clientDtoCreateToClient(ClientDtoCreate clientDtoCreate) {
        if (clientDtoCreate == null) {
            return null;
        }
        Client client = new Client();
        client.setId(null);
        client.setFio(clientDtoCreate.getFio());
        client.setPassport(clientDtoCreate.getPassport());
        client.setPhone(clientDtoCreate.getPhone());
        return client;
    }


    @Override
    public List<ClientDto> clientListToClientDtoList(List<Client> clientList) {
        if (clientList == null) {
            return null;
        }
        return clientList.stream()
                .map(s -> clientToClientDto(s))
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> clientDtoListToClientList(List<ClientDto> clientDtoList) {
        if (clientDtoList == null) {
            return null;
        }
        return clientDtoList.stream()
                .map(s -> clientDtoToClient(s))
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> clientDtoCreateListToClientList(List<ClientDtoCreate> clientDtoCreateList) {
        if (clientDtoCreateList == null) {
            return null;
        }
        return clientDtoCreateList.stream()
                .map(s -> clientDtoCreateToClient(s))
                .collect(Collectors.toList());
    }
}
