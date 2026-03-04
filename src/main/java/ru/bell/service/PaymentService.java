package ru.bell.service;

import ru.bell.dto.PaymentDto;
import ru.bell.exception.IncorrectPaymentSumException;
import ru.bell.exception.LeasingContractFoundException;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {

    void addPaymentForLeasingContract(Integer numberOfLeasingContract, Integer numberOfPayment, BigDecimal sumOfMoney)
            throws IncorrectPaymentSumException, LeasingContractFoundException;

    List<PaymentDto> getAllPaymentsForLeasingContract(Integer numberOfLeasingContract);
}
