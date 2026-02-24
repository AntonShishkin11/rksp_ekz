package ru.rksp.shishkin_processor_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.rksp.shishkin_processor_service.entity.RawOrderEvent;

public interface RawOrderEventRepository extends JpaRepository<RawOrderEvent, Integer> {}