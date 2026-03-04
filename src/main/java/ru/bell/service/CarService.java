package ru.bell.service;

import ru.bell.dto.CarDto;
import ru.bell.dto.CarCriteria;

import java.util.List;

public interface CarService {

    void addNewCar(CarDto car);

    List<CarDto> getAllCars();

    List<CarDto> getAllCarsNotInLeasing();

    List<CarDto> getCarByCriteria(CarCriteria carCriteria);

    void deleteCar(CarCriteria carCriteria);
}
