package ru.bell.validator.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.dto.CarDto;
import ru.bell.dto.CarStatusDto;
import ru.bell.entity.Car;
import ru.bell.entity.CarStatus;
import ru.bell.exception.VinInputException;
import ru.bell.exception.YearInputException;
import ru.bell.repository.CarRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CarValidatorTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarValidatorImpl carValidator;

    @BeforeEach
    public void init() {
        carValidator = new CarValidatorImpl(carRepository);
    }

    @Test
    public void validateVinTest_whenVinIsNull() {
        VinInputException exception = assertThrows(VinInputException.class, () -> carValidator.validateVin(null));

        assertEquals("Не введен VIN", exception.getMessage());
        verifyNoInteractions(carRepository);
    }

    @Test
    public void validateVinTest_whenVinIsBlank() {
        VinInputException exception = assertThrows(VinInputException.class, () -> carValidator.validateVin(""));

        assertEquals("Не введен VIN", exception.getMessage());
        verifyNoInteractions(carRepository);
    }

    @Test
    public void validateVinTest_whenVinHasIncorrectLength() {
        VinInputException exception = assertThrows(VinInputException.class, () -> carValidator.validateVin("111"));

        assertEquals("Не введен VIN", exception.getMessage());
        verifyNoInteractions(carRepository);
    }

    @Test
    public void validateVINTest_whenVINHasIncorrectLetters() {
        VinInputException exception =
                assertThrows(VinInputException.class, () -> carValidator.validateVin("11111111111=+-?#!"));

        assertEquals("Это не VIN", exception.getMessage());
        verifyNoInteractions(carRepository);
    }

    @Test
    public void validateVINTest_whenVINIsInDB() {
        List<Car> carList = createCarList();
        when(carRepository.findAll()).thenReturn(carList);
        VinInputException exception =
                assertThrows(VinInputException.class, () -> carValidator.validateVin("11111111111111111"));

        assertEquals("VIN не уникален", exception.getMessage());
        verify(carRepository).findAll();
        verifyNoMoreInteractions(carRepository);
    }

    @Test
    public void validateVINTest_whenVINIsNotInDB() {
        List<Car> carList = List.of(createCarAnother());
        when(carRepository.findAll()).thenReturn(carList);

        assertDoesNotThrow(() -> carValidator.validateVin("11111111111111111"));

        verify(carRepository).findAll();
        verifyNoMoreInteractions(carRepository);
    }

    @Test
    public void validateYearTest_whenYearIsCorrect() {
        assertDoesNotThrow(() -> carValidator.validateYear(2020));
        verifyNoInteractions(carRepository);
    }

    @Test
    public void validateYearTest_whenYearIsNull() {
        YearInputException exception =
                assertThrows(YearInputException.class, () -> carValidator.validateYear(null));
        assertEquals("Год не прошел валидацию", exception.getMessage());
    }

    @Test
    public void validateYearTest_whenYearIsGreaterThan2024() {
        YearInputException exception =
                assertThrows(YearInputException.class, () -> carValidator.validateYear(2026));
        assertEquals("Год не прошел валидацию", exception.getMessage());
    }

    @Test
    public void validateYearTest_whenYearIsLessThan2000() {
        YearInputException exception =
                assertThrows(YearInputException.class, () -> carValidator.validateYear(1992));
        assertEquals("Год не прошел валидацию", exception.getMessage());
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
}
