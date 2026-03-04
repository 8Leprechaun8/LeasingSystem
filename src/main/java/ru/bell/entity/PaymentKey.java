package ru.bell.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class PaymentKey implements Serializable {

    @Column(name = "number", nullable = false)
    private Integer number;

    @Column(name = "number_of_contract")
    private Integer leasingContractNumber;

    public PaymentKey() {
    }

    public PaymentKey(Integer number, Integer leasingContractNumber) {
        this.number = number;
        this.leasingContractNumber = leasingContractNumber;
    }

    public Integer getNumber() {
        return number;
    }

    public Integer getLeasingContractNumber() {
        return leasingContractNumber;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public void setLeasingContractNumber(Integer leasingContractNumber) {
        this.leasingContractNumber = leasingContractNumber;
    }

    @Override
    public String toString() {
        return "PaymentKey{" +
                "number=" + number +
                ", leasingContractNumber=" + leasingContractNumber +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PaymentKey that)) return false;
        return Objects.equals(number, that.number) && Objects.equals(leasingContractNumber, that.leasingContractNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, leasingContractNumber);
    }
}
