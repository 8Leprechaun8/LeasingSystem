package ru.bell.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.bell.entity.LeasingContract;

import java.util.List;

@Repository
public interface LeasingContractRepository extends JpaRepository<LeasingContract, Integer>, JpaSpecificationExecutor<LeasingContract> {

    LeasingContract findByNumber(Integer number);

    @Query("FROM LeasingContract lc WHERE lc.client.id = :number")
    List<LeasingContract> findAllByClientNumber(@Param(value = "number") Integer numberOfClient);

    @Modifying
    @Query("UPDATE LeasingContract lc SET lc.leasingContractStatus = 'CLOSED' WHERE lc.number = :number")
    void closeContract(@Param(value = "number") Integer id);
}
