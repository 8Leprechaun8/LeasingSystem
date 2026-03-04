package ru.bell.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "DTO платежа")
public class PaymentDto {

    @Schema(description = "Порядковый номер платежа", example = "2")
    private Integer number;

    @Schema(description = "Сумма платежа", example = "10234")
    private BigDecimal sum;

    @Schema(description = "Статус платежа", example = "PAID")
    private PaymentStatusDto paymentStatus;

    @Schema(description = "Номер контракта", example = "1")
    private Integer leasingContractNumber;

    public PaymentDto(){
    }

    public PaymentDto(Integer number, BigDecimal sum, PaymentStatusDto paymentStatus, Integer leasingContractNumber) {
        this.number = number;
        this.sum = sum;
        this.paymentStatus = paymentStatus;
        this.leasingContractNumber = leasingContractNumber;
    }

    public Integer getNumber() {
        return number;
    }

    public BigDecimal getSum() {
        return sum;
    }

    public PaymentStatusDto getPaymentStatus() {
        return paymentStatus;
    }

    public Integer getLeasingContractNumber() {
        return leasingContractNumber;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public void setSum(BigDecimal sum) {
        this.sum = sum;
    }

    public void setPaymentStatus(PaymentStatusDto paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setLeasingContractNumber(Integer leasingContractNumber) {
        this.leasingContractNumber = leasingContractNumber;
    }
}
