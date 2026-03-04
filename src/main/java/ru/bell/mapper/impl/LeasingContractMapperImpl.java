package ru.bell.mapper.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.bell.dto.LeasingContractDto;
import ru.bell.dto.LeasingContractDtoCreate;
import ru.bell.dto.LeasingContractStatusDto;
import ru.bell.entity.Car;
import ru.bell.entity.Client;
import ru.bell.entity.LeasingContract;
import ru.bell.entity.LeasingContractStatus;
import ru.bell.mapper.CarMapper;
import ru.bell.mapper.ClientMapper;
import ru.bell.mapper.LeasingContractMapper;
import ru.bell.mapper.PaymentMapper;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LeasingContractMapperImpl implements LeasingContractMapper {

    private CarMapper carMapper;
    private ClientMapper clientMapper;
    private PaymentMapper paymentMapper;

    @Autowired
    public LeasingContractMapperImpl(CarMapper carMapper, ClientMapper clientMapper, PaymentMapper paymentMapper) {
        this.carMapper = carMapper;
        this.clientMapper = clientMapper;
        this.paymentMapper = paymentMapper;
    }

    @Override
    public LeasingContractDto leasingContractToLeasingContractDto(LeasingContract leasingContract) {
        if (leasingContract == null) {
            return null;
        }
        LeasingContractDto leasingContractDto = new LeasingContractDto();
        leasingContractDto.setNumber(leasingContract.getNumber());
        leasingContractDto.setClient(clientMapper.clientToClientDto(leasingContract.getClient()));
        leasingContractDto.setCar(carMapper.carToCarDto(leasingContract.getCar()));
        leasingContractDto.setDownPayment(leasingContract.getDownPayment());
        leasingContractDto.setPeriodInMonths(leasingContract.getPeriodInMonths());
        leasingContractDto.setRate(leasingContract.getRate());
        leasingContractDto.setLeasingContractStatus(
                leasingContractStatusToLeasingContractStatusDto(leasingContract.getLeasingContractStatus()));
        leasingContractDto.setPaymentList(paymentMapper.paymentListToPaymentDtoList(leasingContract.getPaymentList()));
        return leasingContractDto;
    }

    @Override
    public LeasingContract leasingContractDtoToLeasingContract(LeasingContractDto leasingContractDto) {
        if (leasingContractDto == null) {
            return null;
        }
        LeasingContract leasingContract = new LeasingContract();
        leasingContract.setClient(clientMapper.clientDtoToClient(leasingContractDto.getClient()));
        leasingContract.setCar(carMapper.carDtoToCar(leasingContractDto.getCar()));
        leasingContract.setNumber(leasingContractDto.getNumber());
        leasingContract.setDownPayment(leasingContractDto.getDownPayment());
        leasingContract.setPeriodInMonths(leasingContractDto.getPeriodInMonths());
        leasingContract.setRate(leasingContractDto.getRate());
        leasingContract.setLeasingContractStatus(
                leasingContractStatusDtoToLeasingContractStatus(leasingContractDto.getLeasingContractStatus()));
        leasingContract.setPaymentList(paymentMapper.paymentDtoListToPaymentList(leasingContractDto.getPaymentList()));
        return leasingContract;
    }

    @Override
    public LeasingContract leasingContractDtoCreateToLeasingContract(LeasingContractDtoCreate leasingContractDtoCreate) {
        if (leasingContractDtoCreate == null) {
            return null;
        }
        LeasingContract leasingContract = new LeasingContract();
        Client client = new Client();
        client.setId(leasingContractDtoCreate.getClientId());
        leasingContract.setClient(client);
        Car car = new Car();
        car.setVin(leasingContractDtoCreate.getCarVin());
        leasingContract.setCar(car);
        leasingContract.setNumber(null);
        leasingContract.setDownPayment(leasingContractDtoCreate.getDownPayment());
        leasingContract.setPeriodInMonths(leasingContractDtoCreate.getPeriodInMonths());
        leasingContract.setRate(leasingContractDtoCreate.getRate());
        leasingContract.setLeasingContractStatus(
                leasingContractStatusDtoToLeasingContractStatus(leasingContractDtoCreate.getLeasingContractStatus()));
        leasingContract.setPaymentList(null);
        return leasingContract;
    }

    @Override
    public List<LeasingContractDto> leasingContractListToLeasingContractDtoList(
            List<LeasingContract> leasingContractList) {
        if (leasingContractList == null) {
            return null;
        }
        return leasingContractList.stream()
                .map(s -> leasingContractToLeasingContractDto(s))
                .collect(Collectors.toList());
    }

    @Override
    public List<LeasingContract> leasingContractDtoListToLeasingContractList(
            List<LeasingContractDto> leasingContractDtoList) {
        if (leasingContractDtoList == null) {
            return null;
        }
        return leasingContractDtoList.stream()
                .map(s -> leasingContractDtoToLeasingContract(s))
                .collect(Collectors.toList());
    }

    @Override
    public List<LeasingContract> leasingContractDtoCreateListToLeasingContractList(
            List<LeasingContractDtoCreate> leasingContractDtoCreateList) {
        if (leasingContractDtoCreateList == null) {
            return null;
        }
        return leasingContractDtoCreateList.stream()
                .map(s -> leasingContractDtoCreateToLeasingContract(s))
                .collect(Collectors.toList());
    }

    private LeasingContractStatusDto leasingContractStatusToLeasingContractStatusDto(
            LeasingContractStatus leasingContractStatus) {
        switch (leasingContractStatus) {
            case ACTIVE:
                return LeasingContractStatusDto.ACTIVE;
            case CLOSED:
                return LeasingContractStatusDto.CLOSED;
            default:
                return LeasingContractStatusDto.ACTIVE;
        }
    }

    private LeasingContractStatus leasingContractStatusDtoToLeasingContractStatus(
            LeasingContractStatusDto leasingContractStatusDto) {
        switch (leasingContractStatusDto) {
            case ACTIVE:
                return LeasingContractStatus.ACTIVE;
            case CLOSED:
                return LeasingContractStatus.CLOSED;
            default:
                return LeasingContractStatus.ACTIVE;
        }
    }
}
