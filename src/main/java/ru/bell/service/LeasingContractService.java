package ru.bell.service;

import ru.bell.dto.LeasingContractDto;
import ru.bell.dto.LeasingContractDtoCreate;
import ru.bell.exception.CarNotFoundException;
import ru.bell.exception.ClientNotFoundException;
import ru.bell.exception.LeasingContractFoundException;

import java.util.List;

public interface LeasingContractService {

    void addLeasingContract(LeasingContractDtoCreate leasingContractDtoCreate) throws
            LeasingContractFoundException, ClientNotFoundException, CarNotFoundException;

    LeasingContractDto getLeasingContractById(Integer id);

    List<LeasingContractDto> getAllByClientNumber(Integer numberOfClient);

    void closeContract(Integer id) throws LeasingContractFoundException;
}
