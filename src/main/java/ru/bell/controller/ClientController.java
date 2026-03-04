package ru.bell.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.ClientCriteria;
import ru.bell.dto.ClientDto;
import ru.bell.dto.ClientDtoCreate;
import ru.bell.exception.PassportInputException;
import ru.bell.exception.PhoneInputException;
import ru.bell.service.ClientService;
import ru.bell.service.impl.ClientServiceImpl;
import ru.bell.validator.ClientValidator;
import ru.bell.validator.impl.ClientValidatorImpl;

import java.util.List;

//@SecurityRequirement(name = "Authorization")
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientValidator clientValidator;
    private final ClientService clientService;

    @Autowired
    public ClientController(ClientValidator clientValidator, ClientService clientService) {
        this.clientValidator = clientValidator;
        this.clientService = clientService;
    }

    @Operation(summary = "Добавление нового клиента (для пользователя) - реализовано через очередь")
    @PreAuthorize("hasRole('ROLE_USER')")
    @PostMapping
    public void addNewClient(@RequestBody ClientDtoCreate clientDtoCreate) throws
            PassportInputException, PhoneInputException {
        clientValidator.validatePassport(clientDtoCreate.getPassport());
        clientValidator.validatePhone(clientDtoCreate.getPhone());
        clientService.addNewClient(clientDtoCreate);
    }

    @Operation(summary = "Получение списка клиентов (для админа)")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping
    public List<ClientDto> getClientList() {
        return clientService.getClientList();
    }

    @Operation(summary = "Получение списка клиентов по критериям (для админа)")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/search")
    public List<ClientDto> getClientByCriteria(@RequestParam(name = "fio", required = false) String fio,
                                               @RequestParam(name = "passport", required = false) String passport,
                                               @RequestParam(name = "phone", required = false) String phone) {
        ClientCriteria clientCriteria = new ClientCriteria(fio, passport, phone);
        return clientService.getClientByCriteria(clientCriteria);
    }

    @Operation(summary = "Удаление клиента по критериям (для админа) - реализовано через очередь")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping
    public void deleteClient(@RequestBody ClientCriteria clientCriteria) {
        clientService.deleteClient(clientCriteria);
    }
}
