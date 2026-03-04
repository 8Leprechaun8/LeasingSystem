package ru.bell.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.CarCriteria;
import ru.bell.dto.CarDto;
import ru.bell.entity.Car;
import ru.bell.entity.CarStatus;
import ru.bell.mapper.CarMapper;
import ru.bell.repository.CarRepository;
import ru.bell.service.CarService;
import ru.bell.specification.CarSpecification;

import java.util.List;

@Service
public class CarServiceImpl implements CarService {

    @Value("${message-queue}")
    private String messageQueue;

    private static final Logger logger = LoggerFactory.getLogger(CarServiceImpl.class);

    private final CarMapper carMapper;
    private final CarRepository carRepository;
    private final ru.bell.rabbitmq.producer.CarMessageProducer carMessageProducerRabbitMQ;
    private final ru.bell.kafka.producer.CarMessageProducer carMessageProducerKafka;

    @Autowired
    public CarServiceImpl(CarMapper carMapper, CarRepository carRepository,
                          ru.bell.rabbitmq.producer.CarMessageProducer carMessageProducerRabbitMQ,
                          ru.bell.kafka.producer.CarMessageProducer carMessageProducerKafka) {
        this.carMapper = carMapper;
        this.carRepository = carRepository;
        this.carMessageProducerRabbitMQ = carMessageProducerRabbitMQ;
        this.carMessageProducerKafka = carMessageProducerKafka;
    }

    @Override
    @Transactional
    public void addNewCar(CarDto car) {
        Car carNew = carMapper.carDtoToCar(car);
        switch (messageQueue) {
            case("rabbitmq"):
                carMessageProducerRabbitMQ.sendCar(carNew, "car.routing.key");
                break;
            case("kafka"):
                carMessageProducerKafka.sendMessage(carNew);
                break;
            default:
                carMessageProducerRabbitMQ.sendCar(carNew, "car.routing.key");
                break;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDto> getAllCars() {
        List<Car> carList = carRepository.findAll();
        logger.info("Получен список всех автомобилей");
        return carMapper.carListToCarDtoList(carList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDto> getAllCarsNotInLeasing() {
        List<Car> carList = carRepository.findAllByCarStatus(CarStatus.AVAILABLE);
        logger.info("Получен список всех автомобилей вне лизинга");
        return carMapper.carListToCarDtoList(carList);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDto> getCarByCriteria(CarCriteria carCriteria) {
        CarSpecification carSpecification = new CarSpecification(carCriteria);
        List<Car> carList = carRepository.findAll(carSpecification);
        logger.info("Получен список всех автомобилей по критерию");
        return carMapper.carListToCarDtoList(carList);
    }

    @Override
    @Transactional
    public void deleteCar(CarCriteria carCriteria) {
        switch (messageQueue) {
            case("rabbitmq"):
                carMessageProducerRabbitMQ.sendCarCriteria(carCriteria, "car.routing.key");
                break;
            case("kafka"):
                carMessageProducerKafka.sendMessage(carCriteria);
                break;
            default:
                carMessageProducerRabbitMQ.sendCarCriteria(carCriteria, "car.routing.key");
                break;
        }
    }
}
