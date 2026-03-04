package ru.bell.validator;

import ru.bell.exception.VinInputException;
import ru.bell.exception.YearInputException;

public interface CarValidator {

    void validateVin(String vin) throws VinInputException;

    void validateYear(Integer year) throws YearInputException;
}
