package ru.bell.kafka.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.bell.dto.CarCriteria;
import ru.bell.entity.Car;
import ru.bell.repository.CarRepository;
import ru.bell.specification.CarSpecification;

@Component("carMessageHandlerKafka")
@KafkaListener(id = "cars-group", topics = "cars")
public class CarMessageHandler {

    private static final Logger logger = LoggerFactory.getLogger(CarMessageHandler.class);

    private CarRepository carRepository;

    @Autowired
    public CarMessageHandler(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @KafkaHandler
    @Transactional
    public void handleCar(Car car) {
        logger.info("Получен автомобиль: " + car.getVin());
        carRepository.save(car);
        logger.info("Добавлен новый автомобиль");
    }

    @KafkaHandler
    @Transactional
    public void handleCarCriteria(CarCriteria carCriteria) {
        logger.info("Получен критерий на удаление автомобиля: " + carCriteria);
        CarSpecification carSpecification = new CarSpecification(carCriteria);
        carRepository.delete(carSpecification);
        logger.info("Удалены автомобили по критерию");
    }

    @KafkaHandler(isDefault = true)
    public void handleUnknown(Object unknown) {
        logger.error("Получен неизвестный тип сообщения: " + unknown.getClass().getName());
    }
}
