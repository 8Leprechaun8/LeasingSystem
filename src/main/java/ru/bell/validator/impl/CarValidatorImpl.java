package ru.bell.validator.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.bell.entity.Car;
import ru.bell.exception.VinInputException;
import ru.bell.exception.YearInputException;
import ru.bell.repository.CarRepository;
import ru.bell.validator.CarValidator;

import java.util.List;
import java.util.Optional;

@Component
public class CarValidatorImpl implements CarValidator {

    private static final Logger logger = LoggerFactory.getLogger(CarValidatorImpl.class);

    private CarRepository carRepository;

    @Autowired
    public CarValidatorImpl(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public void validateVin(String vin) throws VinInputException {
        if (vin == null || vin.isBlank() || vin.length() != 17) {
            logger.error("VIN не является корректным");
            throw new VinInputException("Не введен VIN");
        }
        char[] array = vin.toLowerCase().toCharArray();
        char[] expectedArray =
                {'0','1','2','3','4','5','6','7','8','9',
                'a','b','c','d','e','f','g','h','i','j',
                'k','l','m','n','o','p','q','r','s','t',
                'w','x','y','z'};
        for (int i = 0; i < array.length; ++i) {
            boolean flag = false;
            for (int j = 0; j < expectedArray.length; ++j) {
                if (array[i] == expectedArray[j]) {
                    flag = true;
                    break;
                }
            }
            if (!flag) {
                logger.error("VIN = " + vin + " не является корректным");
                throw new VinInputException("Это не VIN");
            }
        }
        List<Car> carList = carRepository.findAll();
        Optional<Car> carOptional =
                carList.stream().filter(c -> c.getVin().equals(vin)).findFirst();
        if (carOptional.isPresent()) {
            logger.error("VIN = " + vin  + " не уникален");
            throw new VinInputException("VIN не уникален");
        }
    }

    @Override
    public void validateYear(Integer year) throws YearInputException {
        if (year == null || year > 2025 || year < 2000) {
            logger.error("Год = " + year + " не прошел валидацию");
            throw new YearInputException("Год не прошел валидацию");
        }
    }
}
