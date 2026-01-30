package com.example.ebank.services.impl;

import com.example.ebank.dto.BankAccountResponse;
import com.example.ebank.dto.CreateBankAccountRequest;
import com.example.ebank.entities.BankAccount;
import com.example.ebank.entities.Client;
import com.example.ebank.enums.AccountStatus;
import com.example.ebank.repositories.BankAccountRepository;
import com.example.ebank.repositories.ClientRepository;
import com.example.ebank.services.BankAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final ClientRepository clientRepository;

    public BankAccountServiceImpl(BankAccountRepository bankAccountRepository,
                                  ClientRepository clientRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.clientRepository = clientRepository;
    }

    @Override
    public BankAccountResponse createAccount(CreateBankAccountRequest request) {

        // Vérifier unicité du RIB
        Optional<BankAccount> existingByRib = bankAccountRepository.findByRib(request.getRib());
        if (existingByRib.isPresent()) {
            throw new RuntimeException("RIB déjà utilisé");
        }

        // Récupérer le client par numéro d'identité
        Optional<Client> clientOpt =
                clientRepository.findByIdentityNumber(request.getClientIdentityNumber());

        if (clientOpt.isEmpty()) {
            throw new RuntimeException("Client introuvable pour ce numéro d'identité");
        }

        Client client = clientOpt.get();

        BigDecimal initialBalance = request.getInitialBalance();
        if (initialBalance == null) {
            initialBalance = BigDecimal.ZERO;
        }

        BankAccount account = new BankAccount();
        account.setRib(request.getRib());
        account.setBalance(initialBalance);
        account.setStatus(AccountStatus.OUVERT);
        account.setClient(client);
        if (initialBalance.compareTo(BigDecimal.ZERO) > 0) {
            account.setLastMovementDate(LocalDateTime.now());
        }

        account = bankAccountRepository.save(account);

        BankAccountResponse resp = new BankAccountResponse();
        resp.setId(account.getId());
        resp.setRib(account.getRib());
        resp.setBalance(account.getBalance());
        resp.setStatus(account.getStatus());
        resp.setClientId(client.getId());
        resp.setClientFullName(client.getFirstName() + " " + client.getLastName());

        return resp;
    }
}
