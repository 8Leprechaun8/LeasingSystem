package ru.bell.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Objects;

@Schema(description = "DTO автомобиля")
public class CarDto {

    @Schema(description = "Уникальный идентификатор автомобиля", example = "12345678901234567")
    private String vin;

    @Schema(description = "Марка автомобиля", example = "brand1")
    private String brand;

    @Schema(description = "Модель автомобиля", example = "model1")
    private String model;

    @Schema(description = "Год выпуска автомобиля", example = "2020")
    private Integer year;

    @Schema(description = "Стоимость", example = "50000")
    private BigDecimal price;

    @Schema(description = "Статус автомобиля", example = "AVAILABLE")
    private CarStatusDto carStatus;

    public CarDto() {
    }

    public CarDto(String vin,
                  String brand,
                  String model,
                  Integer year,
                  BigDecimal price,
                  CarStatusDto carStatus) {
        this.vin = vin;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.price = price;
        this.carStatus = carStatus;
    }

    public String getVin() {
        return vin;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public Integer getYear() {
        return year;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public CarStatusDto getCarStatus() {
        return carStatus;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setCarStatus(CarStatusDto carStatus) {
        this.carStatus = carStatus;
    }
}
