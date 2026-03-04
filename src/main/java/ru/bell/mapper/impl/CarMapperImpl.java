package ru.bell.mapper.impl;

import org.springframework.stereotype.Component;
import ru.bell.dto.CarDto;
import ru.bell.dto.CarStatusDto;
import ru.bell.entity.Car;
import ru.bell.entity.CarStatus;
import ru.bell.mapper.CarMapper;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CarMapperImpl implements CarMapper {

    public CarMapperImpl() {
    }

    @Override
    public CarDto carToCarDto(Car car) {
        if (car == null) {
            return null;
        }
        CarDto carDto = new CarDto();
        carDto.setVin(car.getVin());
        carDto.setBrand(car.getBrand());
        carDto.setModel(car.getModel());
        carDto.setYear(car.getYear());
        carDto.setPrice(car.getPrice());
        carDto.setCarStatus(carStatusToCarStatusDto(car.getCarStatus()));
        return carDto;
    }

    @Override
    public Car carDtoToCar(CarDto carDto) {
        if (carDto == null) {
            return null;
        }
        Car car = new Car();
        car.setVin(carDto.getVin());
        car.setBrand(carDto.getBrand());
        car.setModel(carDto.getModel());
        car.setYear(carDto.getYear());
        car.setPrice(carDto.getPrice());
        car.setCarStatus(carStatusDtoToCarStatus(carDto.getCarStatus()));
        return car;
    }

    @Override
    public List<CarDto> carListToCarDtoList(List<Car> carList) {
        if (carList == null) {
            return null;
        }
        return carList.stream()
                .map(s -> carToCarDto(s))
                .collect(Collectors.toList());
    }

    @Override
    public List<Car> carDtoListToCarList(List<CarDto> carDtoList) {
        if (carDtoList == null) {
            return null;
        }
        return carDtoList.stream()
                .map(s -> carDtoToCar(s))
                .collect(Collectors.toList());
    }

    private CarStatusDto carStatusToCarStatusDto(CarStatus carStatus) {
        switch (carStatus) {
            case AVAILABLE:
                return CarStatusDto.AVAILABLE;
            case IN_LEASING:
                return CarStatusDto.IN_LEASING;
            default:
                return CarStatusDto.AVAILABLE;
        }
    }

    private CarStatus carStatusDtoToCarStatus(CarStatusDto carStatusDto) {
        switch (carStatusDto) {
            case AVAILABLE:
                return CarStatus.AVAILABLE;
            case IN_LEASING:
                return CarStatus.IN_LEASING;
            default:
                return CarStatus.AVAILABLE;
        }
    }
}
