package com.learning.paymentsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learning.paymentsystem.model.ProcessedEvent;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String>{

}
