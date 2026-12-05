package com.learning.paymentsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learning.paymentsystem.model.OutboxEvent;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long>{
	List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(String status);
}
