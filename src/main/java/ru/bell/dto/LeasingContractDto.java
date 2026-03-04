package ru.bell.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Schema(description = "DTO контракта")
public class LeasingContractDto {

    @Schema(description = "Уникальный идентификатор контракта", example = "1")
    private Integer number;

    @Schema(description = "DTO автомобиля")
    private CarDto car;

    @Schema(description = "DTO клиента")
    private ClientDto client;

    @Schema(description = "Длительность контракта в месяцах", example = "3")
    private Integer periodInMonths;

    @Schema(description = "Первоначальный взнос", example = "10000")
    private BigDecimal downPayment;

    @Schema(description = "Годовая процентная ставка в процентах", example = "10")
    private Double rate;

    @Schema(description = "Статус контракта", example = "ACTIVE")
    private LeasingContractStatusDto leasingContractStatus;

    @Schema(description = "Лист платежей")
    private List<PaymentDto> paymentList;

    public LeasingContractDto() {
    }

    public LeasingContractDto(Integer number,
                              CarDto car,
                              ClientDto client,
                              Integer periodInMonths,
                              BigDecimal downPayment,
                              Double rate,
                              LeasingContractStatusDto leasingContractStatus,
                              List<PaymentDto> paymentList) {
        this.number = number;
        this.car = car;
        this.client = client;
        this.periodInMonths = periodInMonths;
        this.downPayment = downPayment;
        this.rate = rate;
        this.leasingContractStatus = leasingContractStatus;
        this.paymentList = paymentList;
    }

    public Integer getNumber() {
        return number;
    }

    public CarDto getCar() {
        return car;
    }

    public ClientDto getClient() {
        return client;
    }

    public Integer getPeriodInMonths() {
        return periodInMonths;
    }

    public BigDecimal getDownPayment() {
        return downPayment;
    }

    public Double getRate() {
        return rate;
    }

    public LeasingContractStatusDto getLeasingContractStatus() {
        return leasingContractStatus;
    }

    public List<PaymentDto> getPaymentList() {
        return paymentList;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public void setCar(CarDto car) {
        this.car = car;
    }

    public void setClient(ClientDto client) {
        this.client = client;
    }

    public void setPeriodInMonths(Integer periodInMonths) {
        this.periodInMonths = periodInMonths;
    }

    public void setDownPayment(BigDecimal downPayment) {
        this.downPayment = downPayment;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }

    public void setLeasingContractStatus(LeasingContractStatusDto leasingContractStatus) {
        this.leasingContractStatus = leasingContractStatus;
    }

    public void setPaymentList(List<PaymentDto> paymentList) {
        this.paymentList = paymentList;
    }

    public BigDecimal calculatePaymentPerMonth() {
        BigDecimal sumOfCredit = (this.car.getPrice().subtract(this.downPayment));
        Double rateForMonth = this.rate / (100.0 * 12);
        Double rateForA = rateForMonth / (1 - Math.pow((1 + rateForMonth), -this.periodInMonths));
        BigDecimal result = sumOfCredit.multiply(BigDecimal.valueOf(rateForA));
        result = result.setScale(2, RoundingMode.HALF_EVEN);
        return result;
    }
}
