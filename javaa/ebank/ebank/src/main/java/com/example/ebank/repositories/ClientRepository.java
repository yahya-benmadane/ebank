package com.example.ebank.repositories;

import com.example.ebank.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByIdentityNumber(String identityNumber);

    Optional<Client> findByEmail(String email);

    // 🔥 pour la recherche simple par mot clé
    List<Client> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrIdentityNumberContainingIgnoreCase(
            String firstName, String lastName, String identityNumber
    );
}
