package ru.bell.dto;

public enum CarStatusDto {

    AVAILABLE("Доступен"),
    IN_LEASING("В лизинге");

    private String value;

    CarStatusDto(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
