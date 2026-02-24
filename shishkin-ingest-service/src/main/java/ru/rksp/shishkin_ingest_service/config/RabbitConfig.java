package ru.rksp.shishkin_ingest_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue eventsRawQueue() {
        return new Queue("events.raw", true);
    }
}