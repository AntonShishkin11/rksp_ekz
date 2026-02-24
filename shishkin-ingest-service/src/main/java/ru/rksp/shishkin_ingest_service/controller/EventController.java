package ru.rksp.shishkin_ingest_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.rksp.shishkin_ingest_service.dto.OrderEvent;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final RabbitTemplate rabbitTemplate;

    @PostMapping
    public ResponseEntity<Void> publish(@RequestBody OrderEvent event) {

        if (event.getEventDate() == null) {
            event.setEventDate(Instant.now());
        }

        rabbitTemplate.convertAndSend("events.raw", event);

        return ResponseEntity.accepted().build();
    }
}