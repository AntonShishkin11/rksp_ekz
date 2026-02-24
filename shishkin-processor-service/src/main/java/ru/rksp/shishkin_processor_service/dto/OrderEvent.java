package ru.rksp.shishkin_processor_service.dto;

import lombok.Data;
import java.time.Instant;

@Data
public class OrderEvent {
    private String orderNumber;
    private String customerPhone;
    private String description;
    private Instant eventDate;
}