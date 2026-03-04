package ru.bell.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO клиента")
public class ClientDto {

    @Schema(description = "Уникальный идентификатор клиента", example = "1")
    private Integer id;

    @Schema(description = "ФИО клиента", example = "Иванов Иван Иванович")
    private String fio;

    @Schema(description = "Паспортные данные клиента", example = "1234 123456")
    private String passport;

    @Schema(description = "Номер телефона клиента", example = "+79027848765")
    private String phone;

    public ClientDto() {
    }

    public ClientDto(String fio, String password, String phone) {
        this.fio = fio;
        this.passport = password;
        this.phone = phone;
    }

    public ClientDto(Integer id, String fio, String password, String phone) {
        this.id = id;
        this.fio = fio;
        this.passport = password;
        this.phone = phone;
    }

    public Integer getId() {
        return id;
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

    public void setId(Integer id) {
        this.id = id;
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
