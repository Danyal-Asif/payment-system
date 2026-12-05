package com.learning.paymentsystem.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learning.paymentsystem.model.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
}
