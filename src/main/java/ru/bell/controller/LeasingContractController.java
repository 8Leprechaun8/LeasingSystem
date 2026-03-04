package ru.bell.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.LeasingContractDto;
import ru.bell.dto.LeasingContractDtoCreate;
import ru.bell.exception.CarNotFoundException;
import ru.bell.exception.ClientNotFoundException;
import ru.bell.exception.LeasingContractFoundException;
import ru.bell.service.LeasingContractService;

import java.util.List;

//@SecurityRequirement(name = "Authorization")
@RestController
@RequestMapping("/api/contracts")
public class LeasingContractController {

    private final LeasingContractService leasingContractService;

    @Autowired
    public LeasingContractController(LeasingContractService leasingContractService) {
        this.leasingContractService = leasingContractService;
    }

    @Operation(summary = "Добавление нового контракта (для админа) - реализовано через очередь")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public void addLeasingContract(@RequestBody LeasingContractDtoCreate leasingContractDtoCreate) throws
            LeasingContractFoundException,
            ClientNotFoundException,
            CarNotFoundException {
        leasingContractService.addLeasingContract(leasingContractDtoCreate);
    }

    @Operation(summary = "Получение контракта по его номеру (для админа и пользователя)")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    @GetMapping("/active")
    public LeasingContractDto getLeasingContractById(@RequestParam(name = "id") Integer id) {
        return leasingContractService.getLeasingContractById(id);
    }

    @Operation(summary = "Получение списка контрактов по номеру клиента (для админа и пользователя)")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    @GetMapping("/client/{clientId}")
    public List<LeasingContractDto> getAllByClientNumber(@PathVariable(name = "clientId") Integer numberOfClient) {
        return leasingContractService.getAllByClientNumber(numberOfClient);
    }

    @Operation(summary = "Закрытие контракта (изменение статуса) по его номеру (для админа) - реализовано через очередь")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PatchMapping("/{number}/close")
    public void closeContract(@PathVariable(name = "number") Integer id) throws LeasingContractFoundException {
        leasingContractService.closeContract(id);
    }
}
