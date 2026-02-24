package ru.rksp.shishkin_processor_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import ru.rksp.shishkin_processor_service.repo.RawOrderEventRepository;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventCountController {

    private final RawOrderEventRepository repository;
    private final JdbcTemplate clickhouseJdbcTemplate;

    @PostMapping("/count")
    public ResponseEntity<Long> countAndStore() {

        long count = repository.count();

        clickhouseJdbcTemplate.update(
                "INSERT INTO order_event_aggregates (created_at, record_count) VALUES (now(), ?)",
                count
        );

        return ResponseEntity.ok(count);
    }
}