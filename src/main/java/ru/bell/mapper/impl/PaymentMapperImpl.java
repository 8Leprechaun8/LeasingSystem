package ru.bell.mapper.impl;

import org.springframework.stereotype.Component;
import ru.bell.dto.PaymentDto;
import ru.bell.dto.PaymentStatusDto;
import ru.bell.entity.Payment;
import ru.bell.entity.PaymentStatus;
import ru.bell.mapper.PaymentMapper;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PaymentMapperImpl implements PaymentMapper {

    public PaymentMapperImpl() {
    }

    @Override
    public PaymentDto paymentToPaymentDto(Payment payment) {
        if (payment == null) {
            return null;
        }
        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setNumber(payment.getNumber());
        paymentDto.setSum(payment.getSum());
        paymentDto.setPaymentStatus(paymentStatusToPaymentStatusDto(payment.getPaymentStatus()));
        paymentDto.setLeasingContractNumber(payment.getLeasingContractNumber());
        return paymentDto;
    }

    @Override
    public Payment paymentDtoToPayment(PaymentDto paymentDto) {
        if (paymentDto == null) {
            return null;
        }
        Payment payment = new Payment();
        payment.setNumber(paymentDto.getNumber());
        payment.setSum(paymentDto.getSum());
        payment.setPaymentStatus(paymentStatusDtoToPaymentStatus(paymentDto.getPaymentStatus()));
        payment.setLeasingContractNumber(paymentDto.getLeasingContractNumber());
        return payment;
    }

    @Override
    public List<PaymentDto> paymentListToPaymentDtoList(List<Payment> paymentList) {
        if (paymentList == null) {
            return null;
        }
        return paymentList.stream()
                .map(s -> paymentToPaymentDto(s))
                .collect(Collectors.toList());
    }

    @Override
    public List<Payment> paymentDtoListToPaymentList(List<PaymentDto> paymentDtoList) {
        if (paymentDtoList == null) {
            return null;
        }
        return paymentDtoList.stream()
                .map(s -> paymentDtoToPayment(s))
                .collect(Collectors.toList());
    }

    private PaymentStatusDto paymentStatusToPaymentStatusDto(PaymentStatus paymentStatus) {
        switch (paymentStatus) {
            case NOT_PAID:
                return PaymentStatusDto.NOT_PAID;
            case PAID:
                return PaymentStatusDto.PAID;
            default:
                return PaymentStatusDto.NOT_PAID;
        }
    }

    private PaymentStatus paymentStatusDtoToPaymentStatus(PaymentStatusDto paymentStatusDto) {
        switch (paymentStatusDto) {
            case NOT_PAID:
                return PaymentStatus.NOT_PAID;
            case PAID:
                return PaymentStatus.PAID;
            default:
                return PaymentStatus.NOT_PAID;
        }
    }
}
