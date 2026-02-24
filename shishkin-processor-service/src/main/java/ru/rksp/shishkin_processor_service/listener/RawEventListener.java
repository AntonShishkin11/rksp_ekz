package ru.rksp.shishkin_processor_service.listener;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.rksp.shishkin_processor_service.dto.OrderEvent;
import ru.rksp.shishkin_processor_service.entity.RawOrderEvent;
import ru.rksp.shishkin_processor_service.repo.RawOrderEventRepository;

@Component
@RequiredArgsConstructor
public class RawEventListener {

    private final RawOrderEventRepository repository;

    @RabbitListener(queues = "events.raw")
    public void handle(OrderEvent event) {
        RawOrderEvent entity = new RawOrderEvent();
        entity.setOrderNumber(event.getOrderNumber());
        entity.setCustomerPhone(event.getCustomerPhone());
        entity.setDescription(event.getDescription());
        entity.setEventDate(event.getEventDate());

        repository.save(entity);
    }
}