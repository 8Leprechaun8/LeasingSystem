package ru.bell.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO критериев клиента")
public class ClientCriteria {

    @Schema(description = "ФИО клиента", example = "Иванов Иван Иванович")
    private String fio;

    @Schema(description = "Паспортные данные клиента", example = "1234 123456")
    private String passport;

    @Schema(description = "Номер телефона клиента", example = "+79027848765")
    private String phone;

    public ClientCriteria() {
    }

    public ClientCriteria(String fio, String passport, String phone) {
        this.fio = fio;
        this.passport = passport;
        this.phone = phone;
    }

    public String getFio() {
        return fio;
    }

    public String getPassport() {
        return passport;
    }

    public String getPhone() {
        return phone;
    }

    public void setFio(String fio) {
        this.fio = fio;
    }

    public void setPassport(String passport) {
        this.passport = passport;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
