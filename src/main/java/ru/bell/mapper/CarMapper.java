package ru.bell.mapper;

import ru.bell.dto.CarDto;
import ru.bell.entity.Car;

import java.util.List;

public interface CarMapper {

    CarDto carToCarDto(Car car);

    Car carDtoToCar(CarDto carDto);

    List<CarDto> carListToCarDtoList(List<Car> carList);

    List<Car> carDtoListToCarList(List<CarDto> carDtoList);
}
