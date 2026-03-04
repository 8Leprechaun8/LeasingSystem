package ru.bell.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "DTO контракта для его создания")
public class LeasingContractDtoCreate {

    @Schema(description = "VIN автомобиля", example = "12345678901234567")
    private String carVin;

    @Schema(description = "Номер клиента", example = "1")
    private Integer clientId;

    @Schema(description = "Длительность контракта в месяцах", example = "3")
    private Integer periodInMonths;

    @Schema(description = "Первоначальный взнос", example = "10000")
    private BigDecimal downPayment;

    @Schema(description = "Годовая процентная ставка в процентах", example = "10")
    private Double rate;

    @Schema(description = "Статус контракта", example = "ACTIVE")
    private LeasingContractStatusDto leasingContractStatus;

    public LeasingContractDtoCreate() {
    }

    public LeasingContractDtoCreate(
            String carVin,
            Integer clientId,
            Integer periodInMonths,
            BigDecimal downPayment,
            Double rate,
            LeasingContractStatusDto leasingContractStatus) {
        this.carVin = carVin;
        this.clientId = clientId;
        this.periodInMonths = periodInMonths;
        this.downPayment = downPayment;
        this.rate = rate;
        this.leasingContractStatus = leasingContractStatus;
    }

    public String getCarVin() {
        return carVin;
    }

    public Integer getClientId() {
        return clientId;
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

    public void setCarVin(String carVin) {
        this.carVin = carVin;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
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
}
