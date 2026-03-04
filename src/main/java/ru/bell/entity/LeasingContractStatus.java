package ru.bell.entity;

public enum LeasingContractStatus {

    ACTIVE("Активен"),
    CLOSED("Закрыт");

    private String value;

    LeasingContractStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
