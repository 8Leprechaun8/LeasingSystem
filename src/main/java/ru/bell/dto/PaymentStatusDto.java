package ru.bell.dto;

public enum PaymentStatusDto {

    PAID("Оплачен"),
    NOT_PAID("Не оплачен");

    private String value;

    PaymentStatusDto(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
