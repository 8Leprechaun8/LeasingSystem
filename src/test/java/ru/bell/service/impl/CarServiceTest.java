package ru.bell.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.dto.CarCriteria;
import ru.bell.dto.CarDto;
import ru.bell.dto.CarStatusDto;
import ru.bell.entity.Car;
import ru.bell.entity.CarStatus;
import ru.bell.mapper.CarMapper;
import ru.bell.repository.CarRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CarServiceTest {
/*
    @Mock
    private CarMapper carMapper;

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarServiceImpl carService;

    @BeforeEach
    public void init() {
        carService = new CarServiceImpl(carMapper, carRepository);
    }

    @Test
    public void addNewCarTest() {
        CarDto carDto = createCarDto();
        Car car = createCar();
        when(carMapper.carDtoToCar(carDto)).thenReturn(car);
        when(carRepository.saveCar(car)).thenReturn(car);
        when(carMapper.carToCarDto(car)).thenReturn(carDto);

        assertEquals(carDto, carService.addNewCar(carDto));

        verify(carMapper).carDtoToCar(carDto);
        verify(carRepository).saveCar(car);
        verify(carMapper).carToCarDto(car);
        verifyNoMoreInteractions(carMapper, carRepository);
    }

    @Test
    public void getAllCarsTest() {
        List<Car> carList = createCarList();
        List<CarDto> carDtoList = createCarListDto();
        when(carRepository.findAllCar()).thenReturn(carList);
        when(carMapper.carListToCarDtoList(carList)).thenReturn(carDtoList);

        List<CarDto> result = carService.getAllCars();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(carDtoList.get(0), result.get(0));
        assertEquals(carDtoList.get(1), result.get(1));
        verify(carRepository).findAllCar();
        verify(carMapper).carListToCarDtoList(carList);
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    public void getAllCarsNotInLeasingTest() {
        List<Car> carList = List.of(createCar());
        List<CarDto> carDtoList = List.of(createCarDto());
        when(carRepository.findAllByCarStatus(CarStatus.AVAILABLE)).thenReturn(carList);
        when(carMapper.carListToCarDtoList(carList)).thenReturn(carDtoList);

        List<CarDto> result = carService.getAllCarsNotInLeasing();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(carDtoList.get(0), result.get(0));
        verify(carRepository).findAllByCarStatus(CarStatus.AVAILABLE);
        verify(carMapper).carListToCarDtoList(carList);
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    public void getCarByCriteriaTest() {
        List<Car> carList = List.of(createCar());
        List<CarDto> carDtoList = List.of(createCarDto());
        CarCriteria carCriteria = new CarCriteria("11111111111111111", "brand1", "model1", 2020);
        when(carRepository.findAllByCriteriaCar(carCriteria)).thenReturn(carList);
        when(carMapper.carListToCarDtoList(carList)).thenReturn(carDtoList);

        List<CarDto> result = carService.getCarByCriteria(carCriteria);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(carDtoList.get(0), result.get(0));
        verify(carRepository).findAllByCriteriaCar(carCriteria);
        verify(carMapper).carListToCarDtoList(carList);
        verifyNoMoreInteractions(carRepository, carMapper);
    }

    @Test
    public void deleteCarTest() {
        List<Car> carList = List.of(createCar());
        List<CarDto> carDtoList = List.of(createCarDto());
        CarCriteria carCriteria = new CarCriteria("11111111111111111", "brand1", "model1", 2020);
        doNothing().when(carRepository).deleteCar(carCriteria);

        carService.deleteCar(carCriteria);

        verify(carRepository).deleteCar(carCriteria);
        verifyNoMoreInteractions(carRepository);
        verifyNoInteractions(carMapper);
    }

    private List<Car> createCarList() {
        return List.of(createCar(), createCarAnother());
    }

    private List<CarDto> createCarListDto() {
        return List.of(createCarDto(), createCarDtoAnother());
    }

    private CarDto createCarDto() {
        CarDto carDto = new CarDto();
        carDto.setVin("11111111111111111");
        carDto.setBrand("brand1");
        carDto.setModel("model1");
        carDto.setPrice(new BigDecimal(500000));
        carDto.setYear(2020);
        carDto.setCarStatus(CarStatusDto.AVAILABLE);
        return carDto;
    }

    private CarDto createCarDtoAnother() {
        CarDto carDto = new CarDto();
        carDto.setVin("22222222222222222");
        carDto.setBrand("brand2");
        carDto.setModel("model2");
        carDto.setPrice(new BigDecimal(600000));
        carDto.setYear(2025);
        carDto.setCarStatus(CarStatusDto.IN_LEASING);
        return carDto;
    }

    private Car createCar() {
        Car car = new Car();
        car.setVin("11111111111111111");
        car.setBrand("brand1");
        car.setModel("model1");
        car.setPrice(new BigDecimal(500000));
        car.setYear(2020);
        car.setCarStatus(CarStatus.AVAILABLE);
        return car;
    }

    private Car createCarAnother() {
        Car car = new Car();
        car.setVin("22222222222222222");
        car.setBrand("brand2");
        car.setModel("model2");
        car.setPrice(new BigDecimal(600000));
        car.setYear(2025);
        car.setCarStatus(CarStatus.IN_LEASING);
        return car;
    }
*/
}

