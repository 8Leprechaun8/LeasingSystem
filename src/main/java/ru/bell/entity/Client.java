package ru.bell.entity;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(generator = "ID_GENERATOR_CLIENT")
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "fio", length = 100, nullable = false)
    private String fio;

    @Column(name = "passport", length = 11, nullable = false)
    private String passport;

    @Column(name = "phone", length = 12, nullable = false)
    private String phone;

    public Client() {
    }

    public Client(String fio, String password, String phone) {
        this.fio = fio;
        this.passport = password;
        this.phone = phone;
    }

    public Client(Integer id, String fio, String password, String phone) {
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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Client client)) return false;
        return Objects.equals(id, client.id) && Objects.equals(fio, client.fio) && Objects.equals(passport, client.passport) && Objects.equals(phone, client.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fio, passport, phone);
    }

    @Override
    public String toString() {
        return "Client{" +
                "id=" + id +
                ", fio='" + fio + '\'' +
                ", passport='" + passport + '\'' +
                ", phone='" + phone + '\'' +
                '}';
    }
}
