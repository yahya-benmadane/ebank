package com.example.ebank.services.impl;

import com.example.ebank.dto.TransferRequest;
import com.example.ebank.dto.TransferResponse;
import com.example.ebank.entities.AppUser;
import com.example.ebank.entities.BankAccount;
import com.example.ebank.entities.Client;
import com.example.ebank.entities.Operation;
import com.example.ebank.enums.AccountStatus;
import com.example.ebank.enums.OperationType;
import com.example.ebank.repositories.AppUserRepository;
import com.example.ebank.repositories.BankAccountRepository;
import com.example.ebank.repositories.OperationRepository;
import com.example.ebank.services.TransferService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional
public class TransferServiceImpl implements TransferService {

    private final AppUserRepository appUserRepository;
    private final BankAccountRepository bankAccountRepository;
    private final OperationRepository operationRepository;

    public TransferServiceImpl(AppUserRepository appUserRepository,
                               BankAccountRepository bankAccountRepository,
                               OperationRepository operationRepository) {
        this.appUserRepository = appUserRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.operationRepository = operationRepository;
    }

    @Override
    public TransferResponse makeTransfer(String login, TransferRequest request) {

        if (request.getFromRib().equals(request.getToRib())) {
            throw new RuntimeException("Le RIB émetteur et le RIB destinataire doivent être différents");
        }

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Le montant du virement doit être strictement positif");
        }

        AppUser user = appUserRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        Client client = user.getClient();
        if (client == null) {
            throw new RuntimeException("Aucun client associé à cet utilisateur");
        }

        BankAccount fromAccount = bankAccountRepository.findByRib(request.getFromRib())
                .orElseThrow(() -> new RuntimeException("Compte émetteur introuvable"));

        // Sécurité : le compte émetteur doit appartenir au client connecté
        if (!fromAccount.getClient().getId().equals(client.getId())) {
            throw new RuntimeException("Vous n’êtes pas propriétaire de ce compte émetteur");
        }

        BankAccount toAccount = bankAccountRepository.findByRib(request.getToRib())
                .orElseThrow(() -> new RuntimeException("Compte destinataire introuvable"));

        // RG_11 : comptes non bloqués / non clôturés
        if (fromAccount.getStatus() == AccountStatus.BLOQUE
                || fromAccount.getStatus() == AccountStatus.CLOTURE) {
            throw new RuntimeException("Le compte émetteur est bloqué ou clôturé");
        }

        if (toAccount.getStatus() == AccountStatus.BLOQUE
                || toAccount.getStatus() == AccountStatus.CLOTURE) {
            throw new RuntimeException("Le compte destinataire est bloqué ou clôturé");
        }

        BigDecimal amount = request.getAmount();

        // RG_12 : solde suffisant
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Solde insuffisant pour effectuer ce virement");
        }

        LocalDateTime now = LocalDateTime.now();

        // RG_13 & RG_14 : débit / crédit
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        fromAccount.setLastMovementDate(now);
        toAccount.setLastMovementDate(now);

        bankAccountRepository.save(fromAccount);
        bankAccountRepository.save(toAccount);

        // RG_15 : tracer les deux opérations
        Operation debitOp = new Operation();
        debitOp.setAccount(fromAccount);
        debitOp.setType(OperationType.DEBIT);
        debitOp.setAmount(amount);
        debitOp.setDate(now);
        debitOp.setLabel("Virement vers " + toAccount.getRib() + " - " + request.getMotif());
        operationRepository.save(debitOp);

        Operation creditOp = new Operation();
        creditOp.setAccount(toAccount);
        creditOp.setType(OperationType.CREDIT);
        creditOp.setAmount(amount);
        creditOp.setDate(now);
        creditOp.setLabel("Virement en votre faveur de " + fromAccount.getRib() + " - " + request.getMotif());
        operationRepository.save(creditOp);

        return new TransferResponse(
                fromAccount.getRib(),
                toAccount.getRib(),
                amount,
                request.getMotif(),
                now,
                fromAccount.getBalance(),
                toAccount.getBalance()
        );
    }
}
