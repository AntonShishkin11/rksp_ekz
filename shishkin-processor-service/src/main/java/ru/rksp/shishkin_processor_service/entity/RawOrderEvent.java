package ru.rksp.shishkin_processor_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "raw_order_events")
@Data
public class RawOrderEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "order_number")
    private String orderNumber;

    @Column(name = "customer_phone")
    private String customerPhone;

    @Column(name = "description")
    private String description;

    @Column(name = "event_date")
    private Instant eventDate;
}