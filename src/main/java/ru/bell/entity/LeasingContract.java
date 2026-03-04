package ru.bell.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;


@Entity
@Table(name = "contracts")
public class LeasingContract {

    @Id
    @GeneratedValue(generator = "ID_GENERATOR_LEASING_CONTRACT")
    @Column(name = "number", nullable = false)
    private Integer number;

    @ManyToOne
    @JoinColumn(name = "car_vin", nullable = false)
    private Car car;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "period_in_months", nullable = false)
    private Integer periodInMonths;

    @Column(name = "down_payment", columnDefinition = "DECIMAL(10,2)", nullable = false)
    private BigDecimal downPayment;

    @Column(name = "rate", columnDefinition = "DECIMAL(10,2)", nullable = false)
    private Double rate;

    @Column(name = "sum", columnDefinition = "DECIMAL(10,2)", nullable = false)
    private BigDecimal sum;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 100, nullable = false)
    private LeasingContractStatus leasingContractStatus;

    @OneToMany(mappedBy = "leasingContract")
    private List<Payment> paymentList;

    public LeasingContract() {
    }

    public LeasingContract(Integer number,
                           Car car,
                           Client client,
                           Integer periodInMonths,
                           BigDecimal downPayment,
                           Double rate,
                           BigDecimal sum,
                           LeasingContractStatus leasingContractStatus,
                           List<Payment> paymentList) {
        this.number = number;
        this.car = car;
        this.client = client;
        this.periodInMonths = periodInMonths;
        this.downPayment = downPayment;
        this.rate = rate;
        this.sum = sum;
        this.leasingContractStatus = leasingContractStatus;
        this.paymentList = paymentList;
    }

    public Integer getNumber() {
        return number;
    }

    public Car getCar() {
        return car;
    }

    public Client getClient() {
        return client;
    }

    public Integer getPeriodInMonths() {
        return periodInMonths;
    }

    public BigDecimal getDownPayment() {
        return downPayment;
    }

    public Double getRate() {
        return rate;
    }

    public BigDecimal getSum() {
        return sum;
    }

    public LeasingContractStatus getLeasingContractStatus() {
        return leasingContractStatus;
    }

    public List<Payment> getPaymentList() {
        return paymentList;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setPeriodInMonths(Integer periodInMonths) {
        this.periodInMonths = periodInMonths;
    }

    public void setDownPayment(BigDecimal downPayment) {
        this.downPayment = downPayment;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }

    public void setSum(BigDecimal sum) {
        this.sum = sum;
    }

    public void setLeasingContractStatus(LeasingContractStatus leasingContractStatus) {
        this.leasingContractStatus = leasingContractStatus;
    }

    public void setPaymentList(List<Payment> paymentList) {
        this.paymentList = paymentList;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof LeasingContract that)) return false;
        return Objects.equals(number, that.number) && Objects.equals(car, that.car) && Objects.equals(client, that.client) && Objects.equals(periodInMonths, that.periodInMonths) && Objects.equals(downPayment, that.downPayment) && Objects.equals(rate, that.rate) && leasingContractStatus == that.leasingContractStatus && Objects.equals(paymentList, that.paymentList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, car, client, periodInMonths, downPayment, rate, leasingContractStatus, paymentList);
    }

    @Override
    public String toString() {
        return "LeasingContract{" +
                "number=" + number +
                ", car=" + car +
                ", client=" + client +
                ", periodInMonths=" + periodInMonths +
                ", downPayment=" + downPayment +
                ", rate=" + rate +
                ", sum=" + sum +
                ", leasingContractStatus=" + leasingContractStatus +
                ", paymentList=" + paymentList +
                '}';
    }

    public BigDecimal calculatePaymentPerMonth() {
        BigDecimal sumOfCredit = (this.car.getPrice().subtract(this.downPayment));
        Double rateForMonth = this.rate / (100.0 * 12);
        Double rateForA = rateForMonth / (1 - Math.pow((1 + rateForMonth), -this.periodInMonths));
        BigDecimal result = sumOfCredit.multiply(BigDecimal.valueOf(rateForA));
        result = result.setScale(2, RoundingMode.HALF_EVEN);
        return result;
    }
}
