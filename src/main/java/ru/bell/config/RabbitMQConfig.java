package ru.bell.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean(value = "leasingExchange")
    public DirectExchange carExchange() {
        return new DirectExchange("leasing.exchange");
    }

    @Bean(value = "carQueue")
    public Queue carQueue() {
        return new Queue("car.queue", true);
    }

    @Bean
    public Binding carBinding(@Qualifier(value = "carQueue") Queue queue,
                              @Qualifier(value = "leasingExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with("car.routing.key");
    }

    @Bean(value = "clientQueue")
    public Queue clientQueue() {
        return new Queue("client.queue", true);
    }

    @Bean
    public Binding clientBinding(@Qualifier(value = "clientQueue") Queue queue,
                                 @Qualifier(value = "leasingExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with("client.routing.key");
    }

    @Bean(value = "contractQueue")
    public Queue contractQueue() {
        return new Queue("contract.queue", true);
    }

    @Bean
    public Binding contractBinding(@Qualifier(value = "contractQueue") Queue queue,
                                   @Qualifier(value = "leasingExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with("contract.routing.key");
    }

    @Bean(value = "paymentQueue")
    public Queue paymentQueue() {
        return new Queue("payment.queue", true);
    }

    @Bean
    public Binding paymentBinding(@Qualifier(value = "paymentQueue") Queue queue,
                                  @Qualifier(value = "leasingExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with("payment.routing.key");
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
