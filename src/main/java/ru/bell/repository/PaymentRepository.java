package ru.bell.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.bell.entity.Payment;
import ru.bell.entity.PaymentKey;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, PaymentKey>, JpaSpecificationExecutor<Payment> {

    @Modifying
    @Query(value = "UPDATE Payment p SET p.paymentStatus = 'PAID' " +
            "WHERE p.paymentKey.number = :numberOfPayment AND p.paymentKey.leasingContractNumber = :numberOfLeasingContract")
    void saveByNumberOfLeasingContractAndNumberOfPayment(
            @Param(value = "numberOfLeasingContract") Integer numberOfLeasingContract,
            @Param(value = "numberOfPayment") Integer numberOfPayment,
            @Param(value = "sumOfMoney") BigDecimal sumOfMoney);

    @Query("FROM Payment p WHERE p.paymentKey.leasingContractNumber = :leasingContractNumber")
    List<Payment> findAllByLeasingContractNumber(@Param(value = "leasingContractNumber") Integer leasingContractNumber);

    @Query(value = "SELECT count(*) FROM payments " +
            "WHERE number_of_contract = :leasingContractNumber AND status = 'NOT_PAID'", nativeQuery = true)
    Integer getCountOfNotPaidPaymentsForLeasingContractNumber(
            @Param(value = "leasingContractNumber") Integer leasingContractNumber);
}
