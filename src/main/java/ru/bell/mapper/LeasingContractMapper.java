package ru.bell.mapper;

import ru.bell.dto.LeasingContractDto;
import ru.bell.dto.LeasingContractDtoCreate;
import ru.bell.entity.LeasingContract;

import java.util.List;

public interface LeasingContractMapper {

    LeasingContractDto leasingContractToLeasingContractDto(LeasingContract leasingContract);

    LeasingContract leasingContractDtoToLeasingContract(LeasingContractDto leasingContractDto);

    LeasingContract leasingContractDtoCreateToLeasingContract(LeasingContractDtoCreate leasingContractDtoCreate);

    List<LeasingContractDto> leasingContractListToLeasingContractDtoList(List<LeasingContract> leasingContractList);

    List<LeasingContract> leasingContractDtoListToLeasingContractList(List<LeasingContractDto> leasingContractDtoList);

    List<LeasingContract> leasingContractDtoCreateListToLeasingContractList(List<LeasingContractDtoCreate> leasingContractDtoCreateList);
}
