package ru.bell.file;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.bell.dto.LeasingContractDto;
import ru.bell.exception.LeasingContractFoundException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FileManagerLeasingContract {

    private static final Logger logger = LoggerFactory.getLogger(FileManagerLeasingContract.class);

    private static final String FILE_LEASING_CONTRACT_TITLE_PREFIX = "leasing_contract_";

    private ObjectMapper objectMapper;

    @Autowired
    public FileManagerLeasingContract(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void writeLeasingContractDto(File file, LeasingContractDto leasingContractDto) {
        try {
            objectMapper.writeValue(file, leasingContractDto);
        } catch (IOException e) {
            logger.error("Ошибка записи в файл: ", e);
        }
    }

    public void addContract(LeasingContractDto leasingContractDto) throws LeasingContractFoundException {
        Integer number = leasingContractDto.getNumber();
        File file = null;
        file = getFile(file, FILE_LEASING_CONTRACT_TITLE_PREFIX, number);
        if (file.exists() && file.length() == 0) {
            writeLeasingContractDto(file, leasingContractDto);
        } else if (file.exists() && file.length() > 0) {
            logger.error("Контракт уже был ранее записан в файл");
            throw new LeasingContractFoundException("Контракт уже был ранее записан в файл");
        } else {
            logger.error("Неизвестная ошибка");
        }
    }

    public void changeContract(LeasingContractDto leasingContractDto) throws LeasingContractFoundException {
        Integer number = leasingContractDto.getNumber();
        File file = null;
        file = getFile(file, FILE_LEASING_CONTRACT_TITLE_PREFIX, number);
        if (file.exists() && file.length() == 0) {
            logger.error("Контракта нет в файле");
            throw new LeasingContractFoundException("Контракта нет в файле");
        } else if (file.exists() && file.length() > 0) {
            writeLeasingContractDto(file, leasingContractDto);
        } else {
            logger.error("Неизвестная ошибка");
        }
    }

    private File getFile(File file, String titlePrefix, Integer number) {
        if (file == null) {
            try {
                String title = titlePrefix + number + ".txt";
                file = new File(title);
                if (file.createNewFile()) {
                    logger.info("Файл " + title + " создан");
                } else {
                    logger.info("Файл " + title + " уже существует");
                }
            } catch (IOException exception) {
                logger.error("Ошибка: ", exception);
            }
            return file;
        } else {
            return file;
        }
    }
}
