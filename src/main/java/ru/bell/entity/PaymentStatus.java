package ru.bell.entity;

public enum PaymentStatus {

    PAID("Оплачен"),
    NOT_PAID("Не оплачен");

    private String value;

    PaymentStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
