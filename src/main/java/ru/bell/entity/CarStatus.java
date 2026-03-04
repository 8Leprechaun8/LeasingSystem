package ru.bell.entity;

public enum CarStatus {

    AVAILABLE("Доступен"),
    IN_LEASING("В лизинге");

    private String value;

    CarStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
