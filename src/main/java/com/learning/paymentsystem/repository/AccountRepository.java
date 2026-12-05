package com.learning.paymentsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.learning.paymentsystem.model.Account;

import jakarta.persistence.LockModeType;

public interface AccountRepository extends JpaRepository<Account, Long>{

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT a from Account a where a.id= :id")
	Account findByIdForUpdate(@Param("id") Long id);
}
