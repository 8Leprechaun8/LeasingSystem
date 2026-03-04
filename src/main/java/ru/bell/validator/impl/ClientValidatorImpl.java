package ru.bell.validator.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.bell.entity.Client;
import ru.bell.exception.PassportInputException;
import ru.bell.exception.PhoneInputException;
import ru.bell.repository.ClientRepository;
import ru.bell.validator.ClientValidator;

import java.util.List;
import java.util.Optional;

@Component
public class ClientValidatorImpl implements ClientValidator {

    private static final Logger logger = LoggerFactory.getLogger(ClientValidatorImpl.class);

    private ClientRepository clientRepository;

    @Autowired
    public ClientValidatorImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public void validatePassport(String passport) throws PassportInputException {
        if (passport == null || passport.isBlank() || passport.length() != 11) {
            logger.error("Не введены паспортные данные");
            throw new PassportInputException("Не введены паспортные данные");
        }
        char[] array = passport.toCharArray();
        char[] expectedArray = {'0','1','2','3','4','5','6','7','8','9'};
        for (int i = 0; i < 10; ++i) {
            if (i == 4) {
                if (array[i] != ' ') {
                    logger.error("Паспортные данные (" + passport + ") неверны");
                    throw new PassportInputException("Паспортные данные неверны");
                }
            } else {
                boolean flag = false;
                for (int j = 0; j < expectedArray.length; ++j) {
                    if (array[i] == expectedArray[j]) {
                        flag = true;
                        break;
                    }
                }
                if(!flag) {
                    logger.error("Паспортные данные (" + passport + ") неверны");
                    throw new PassportInputException("Паспортные данные неверны");
                }
            }
        }
        List<Client> clientList = clientRepository.findAll();
        Optional<Client> clientOptional =
                clientList.stream().filter(c -> c.getPassport().equals(passport)).findFirst();
        if (clientOptional.isPresent()) {
            logger.error("Паспортные данные (" + passport + ") не уникальны");
            throw new PassportInputException("Паспортные данные не уникальны");
        }
    }

    @Override
    public void validatePhone(String phone) throws PhoneInputException {
        if (phone == null || phone.isBlank() || phone.length() != 12) {
            logger.error("Не введен номер телефона");
            throw new PhoneInputException("Не введен номер телефона");
        }
        char[] array = phone.toCharArray();
        char[] expectedArray = {'0','1','2','3','4','5','6','7','8','9'};
        for (int i = 0; i < 12; ++i) {
            if (i == 0) {
                if (array[0] != '+') {
                    logger.error("Номер телефона (" + phone + ") неверен");
                    throw new PhoneInputException("Номер телефона неверен");
                }
            } else {
                boolean flag = false;
                for (int j = 0; j < expectedArray.length; ++j) {
                    if (array[i] == expectedArray[j]) {
                        flag = true;
                        break;
                    }
                }
                if(!flag) {
                    logger.error("Номер телефона (" + phone + ") неверен");
                    throw new PhoneInputException("Номер телефона неверен");
                }
            }
        }
        List<Client> clientList = clientRepository.findAll();
        Optional<Client> clientOptional =
                clientList.stream().filter(c -> c.getPhone().equals(phone)).findFirst();
        if (clientOptional.isPresent()) {
            logger.error("Номер телефона (" + phone + ") не уникален");
            throw new PhoneInputException("Номер телефона не уникален");
        }
    }
}
