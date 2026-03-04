package ru.bell.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.bell.dto.CarCriteria;
import ru.bell.entity.Car;

@Service("carMessageProducerRabbitMQ")
public class CarMessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(CarMessageProducer.class);

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public CarMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendCar(Car car, String routingKey) {
        rabbitTemplate.convertAndSend("leasing.exchange", routingKey, car);
        logger.info("Sent: " + car);
    }

    public void sendCarCriteria(CarCriteria carCriteria, String routingKey) {
        rabbitTemplate.convertAndSend("leasing.exchange", routingKey, carCriteria);
        logger.info("Sent: " + carCriteria);
    }
}
