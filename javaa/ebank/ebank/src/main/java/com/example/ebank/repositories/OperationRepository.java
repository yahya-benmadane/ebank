package com.example.ebank.repositories;

import com.example.ebank.entities.BankAccount;
import com.example.ebank.entities.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationRepository extends JpaRepository<Operation, Long> {
    Page<Operation> findByAccountOrderByDateDesc(BankAccount account, Pageable pageable);
}
