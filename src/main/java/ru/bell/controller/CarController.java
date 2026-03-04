package ru.bell.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.CarCriteria;
import ru.bell.dto.CarDto;
import ru.bell.exception.VinInputException;
import ru.bell.exception.YearInputException;
import ru.bell.service.CarService;
import ru.bell.service.impl.CarServiceImpl;
import ru.bell.validator.CarValidator;
import ru.bell.validator.impl.CarValidatorImpl;

import java.util.List;

//@SecurityRequirement(name = "Authorization")
@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarValidator carValidator;
    private final CarService carService;

    @Autowired
    public CarController(CarValidator carValidator, CarService carService) {
        this.carValidator = carValidator;
        this.carService = carService;
    }

    @Operation(summary = "Добавление нового автомобиля (для админа) - реализовано через очередь")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public void addNewCar(@RequestBody CarDto car) throws VinInputException, YearInputException {
        carValidator.validateVin(car.getVin());
        carValidator.validateYear(car.getYear());
        carService.addNewCar(car);
    }

    @Operation(summary = "Получение списка всех автомобилей (для админа)")
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public List<CarDto> getAllCars() {
        return carService.getAllCars();
    }

    @Operation(summary = "Получение списка доступных автомобилей, то есть не в лизинге (для админа и пользователя)")
    @GetMapping("/available")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    public List<CarDto> getAllCarsNotInLeasing() {
        return carService.getAllCarsNotInLeasing();
    }

    @Operation(summary = "Получение списка автомобилей по критериям (для админа и пользователя)")
    @PreAuthorize("hasRole('ROLE_USER') or hasRole('ROLE_ADMIN')")
    @GetMapping("/search")
    public List<CarDto> getCarByParameters(
            @RequestParam(name = "vin", required = false) String vin,
            @RequestParam(name = "brand", required = false) String brand,
            @RequestParam(name = "model", required = false) String model,
            @RequestParam(name = "year", required = false) Integer year) {
        CarCriteria carCriteria = new CarCriteria(vin, brand, model, year);
        return carService.getCarByCriteria(carCriteria);
    }

    @Operation(summary = "Удаление автомобиля по критериям (для админа) - реализовано через очередь")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping
    public void deleteCar(@RequestBody CarCriteria carCriteria) {
        carService.deleteCar(carCriteria);
    }
}
