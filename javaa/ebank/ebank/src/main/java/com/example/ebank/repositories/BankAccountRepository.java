package com.example.ebank.repositories;

import com.example.ebank.entities.BankAccount;
import com.example.ebank.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    Optional<BankAccount> findByRib(String rib);

    // 🔥 Pour récupérer tous les comptes d’un client
    List<BankAccount> findByClient(Client client);
}
