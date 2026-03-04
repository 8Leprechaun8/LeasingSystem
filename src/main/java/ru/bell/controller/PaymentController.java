package ru.bell.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.PaymentDto;
import ru.bell.exception.IncorrectPaymentSumException;
import ru.bell.exception.LeasingContractFoundException;
import ru.bell.service.PaymentService;

import java.math.BigDecimal;
import java.util.List;

//@SecurityRequirement(name = "Authorization")
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Произведение нового платежа по номеру контракта, номеру платежа, с указанием суммы (для пользователя) - реализовано через очередь")
    @PreAuthorize("hasRole('ROLE_USER')")
    @PostMapping
    public void addPaymentForLeasingContract(
            @RequestParam(name = "numberOfContract") Integer numberOfLeasingContract,
            @RequestParam(name = "numberOfPayment") Integer numberOfPayment,
            @RequestParam(name = "sumOfMoney") BigDecimal sumOfMoney)
            throws IncorrectPaymentSumException, LeasingContractFoundException {
        paymentService.addPaymentForLeasingContract(numberOfLeasingContract, numberOfPayment, sumOfMoney);
    }

    @Operation(summary = "Получение списка всех платежей по номеру контракта (для админа и пользователя)")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    @GetMapping("/contract/{number}")
    public List<PaymentDto> getAllPaymentsForLeasingContract(
            @PathVariable(name = "number") Integer numberOfLeasingContract) {
        return paymentService.getAllPaymentsForLeasingContract(numberOfLeasingContract);
    }
}
