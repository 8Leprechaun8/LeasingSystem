package ru.bell.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "payments")
public class Payment {

    @EmbeddedId
    private PaymentKey paymentKey;

    @Column(name = "sum", columnDefinition = "DECIMAL(10,2)", nullable = false)
    private BigDecimal sum;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 100, nullable = false)
    private PaymentStatus paymentStatus;

    @ManyToOne
    @JoinColumn(name = "number_of_contract", nullable = false)
    @MapsId("leasingContractNumber")
    private LeasingContract leasingContract;

    public Payment() {
    }

    public Payment(PaymentKey paymentKey, BigDecimal sum, PaymentStatus paymentStatus) {
        this.paymentKey = paymentKey;
        this.sum = sum;
        this.paymentStatus = paymentStatus;
    }

    public PaymentKey getPaymentKey() {
        return paymentKey;
    }

    public Integer getNumber() {
        PaymentKey paymentKey = getPaymentKey();
        return paymentKey == null ? null : paymentKey.getNumber();
    }

    public Integer getLeasingContractNumber() {
        PaymentKey paymentKey = getPaymentKey();
        return paymentKey == null ? null : paymentKey.getLeasingContractNumber();
    }

    public BigDecimal getSum() {
        return sum;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public LeasingContract getLeasingContract() {
        return leasingContract;
    }

    public void setPaymentKey(PaymentKey paymentKey) {
        this.paymentKey = paymentKey;
    }

    public void setSum(BigDecimal sum) {
        this.sum = sum;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setLeasingContract(LeasingContract leasingContract) {
        this.leasingContract = leasingContract;
    }

    public void setNumber(Integer number) {
        PaymentKey paymentKey = getPaymentKey();
        if (paymentKey != null) {
            paymentKey.setNumber(number);
        } else {
            PaymentKey paymentKeyNew = new PaymentKey();
            paymentKeyNew.setNumber(number);
            setPaymentKey(paymentKeyNew);
        }
    }

    public void setLeasingContractNumber(Integer leasingContractNumber) {
        PaymentKey paymentKey = getPaymentKey();
        if (paymentKey != null) {
            paymentKey.setLeasingContractNumber(leasingContractNumber);
        } else {
            PaymentKey paymentKeyNew = new PaymentKey();
            paymentKeyNew.setLeasingContractNumber(leasingContractNumber);
            setPaymentKey(paymentKeyNew);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Payment payment)) return false;
        return Objects.equals(paymentKey, payment.paymentKey) && Objects.equals(sum, payment.sum) && paymentStatus == payment.paymentStatus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentKey, sum, paymentStatus);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentKey=" + paymentKey +
                ", sum=" + sum +
                ", paymentStatus=" + paymentStatus +
                '}';
    }
}
