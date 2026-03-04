package ru.bell.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.bell.entity.Car;
import ru.bell.entity.CarStatus;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, String>, JpaSpecificationExecutor<Car> {

    List<Car> findAllByCarStatus(CarStatus carStatus);

    @Modifying
    @Query("UPDATE Car c SET c.carStatus = :newStatus WHERE c.vin = :vin")
    void changeCarStatus(@Param(value = "vin") String vin,
                         @Param(value = "newStatus") CarStatus newStatus);
}
