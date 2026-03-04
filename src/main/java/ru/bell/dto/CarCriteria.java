package ru.bell.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO критериев автомобиля")
public class CarCriteria {

    @Schema(description = "Уникальный идентификатор автомобиля", example = "12345678901234567")
    private String vin;

    @Schema(description = "Марка автомобиля", example = "brand1")
    private String brand;

    @Schema(description = "Модель автомобиля", example = "model1")
    private String model;

    @Schema(description = "Год выпуска автомобиля", example = "2020")
    private Integer year;

    public CarCriteria() {
    }

    public CarCriteria(String vin, String brand, String model, Integer year) {
        this.vin = vin;
        this.brand = brand;
        this.model = model;
        this.year = year;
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
}
