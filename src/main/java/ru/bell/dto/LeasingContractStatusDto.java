package ru.bell.dto;

public enum LeasingContractStatusDto {

    ACTIVE("Активен"),
    CLOSED("Закрыт");

    private String value;

    LeasingContractStatusDto(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
