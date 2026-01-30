package com.example.ebank.services.impl;

import com.example.ebank.dto.*;
import com.example.ebank.entities.AppUser;
import com.example.ebank.entities.BankAccount;
import com.example.ebank.entities.Client;
import com.example.ebank.entities.Operation;
import com.example.ebank.repositories.AppUserRepository;
import com.example.ebank.repositories.BankAccountRepository;
import com.example.ebank.repositories.OperationRepository;
import com.example.ebank.services.ClientDashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClientDashboardServiceImpl implements ClientDashboardService {

    private final AppUserRepository appUserRepository;
    private final BankAccountRepository bankAccountRepository;
    private final OperationRepository operationRepository;

    public ClientDashboardServiceImpl(AppUserRepository appUserRepository,
                                      BankAccountRepository bankAccountRepository,
                                      OperationRepository operationRepository) {
        this.appUserRepository = appUserRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.operationRepository = operationRepository;
    }

    @Override
    public ClientDashboardResponse getDashboard(String login, String accountRib, int page, int size) {

        AppUser user = appUserRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        Client client = user.getClient();
        if (client == null) {
            throw new RuntimeException("Aucun client associé à cet utilisateur");
        }

        List<BankAccount> accounts = bankAccountRepository.findByClient(client);

        if (accounts.isEmpty()) {
            // Pas de comptes => pas d'opérations
            OperationsPageDto emptyOps = new OperationsPageDto(
                    Collections.emptyList(), 0, size, 0, 0
            );
            return new ClientDashboardResponse(Collections.emptyList(), null, emptyOps);
        }

        // Déterminer le compte sélectionné
        BankAccount selectedAccount;

        if (accountRib != null && !accountRib.isBlank()) {
            selectedAccount = accounts.stream()
                    .filter(a -> a.getRib().equals(accountRib))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Compte non trouvé pour ce client"));
        } else {
            // Compte récemment mouvementé (lastMovementDate le plus récent)
            selectedAccount = accounts.get(0);
            for (BankAccount acc : accounts) {
                LocalDateTime accDate = acc.getLastMovementDate();
                LocalDateTime selectedDate = selectedAccount.getLastMovementDate();
                if (accDate != null && (selectedDate == null || accDate.isAfter(selectedDate))) {
                    selectedAccount = acc;
                }
            }
        }

        // 10 dernières opérations (ou page demandée)
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Operation> operationsPage =
                operationRepository.findByAccountOrderByDateDesc(selectedAccount, pageRequest);

        List<OperationDto> operationDtos = operationsPage.getContent().stream()
                .map(op -> new OperationDto(
                        op.getId(),
                        op.getLabel(),
                        op.getType(),
                        op.getAmount(),
                        op.getDate()
                ))
                .collect(Collectors.toList());

        OperationsPageDto operationsPageDto = new OperationsPageDto(
                operationDtos,
                operationsPage.getNumber(),
                operationsPage.getSize(),
                operationsPage.getTotalElements(),
                operationsPage.getTotalPages()
        );

        // Liste des comptes pour la liste déroulante
        Long selectedAccountId = selectedAccount.getId();

        List<AccountSummaryDto> accountDtos = accounts.stream()
                .map(acc -> new AccountSummaryDto(
                        acc.getId(),
                        acc.getRib(),
                        acc.getBalance(),
                        acc.getStatus(),
                        // ✅ on utilise selectedAccountId, qui est effectively final
                        acc.getId().equals(selectedAccountId)
                ))
                .collect(Collectors.toList());

        return new ClientDashboardResponse(
                accountDtos,
                selectedAccount.getRib(),
                operationsPageDto
        );
    }
}
