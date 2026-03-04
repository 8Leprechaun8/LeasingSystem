package ru.bell.mapper;

import ru.bell.dto.PaymentDto;
import ru.bell.entity.Payment;

import java.util.List;

public interface PaymentMapper {

    PaymentDto paymentToPaymentDto(Payment payment);

    Payment paymentDtoToPayment(PaymentDto paymentDto);

    List<PaymentDto> paymentListToPaymentDtoList(List<Payment> paymentList);

    List<Payment> paymentDtoListToPaymentList(List<PaymentDto> paymentDtoList);
}
