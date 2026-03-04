package ru.bell.validator;

import ru.bell.exception.PassportInputException;
import ru.bell.exception.PhoneInputException;

public interface ClientValidator {

    void validatePassport(String passport) throws PassportInputException;

    void validatePhone(String phone) throws PhoneInputException;
}
