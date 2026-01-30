package com.example.ebank.web.controllers;

import com.example.ebank.dto.BankAccountResponse;
import com.example.ebank.dto.CreateBankAccountRequest;
import com.example.ebank.services.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4200"})
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    // UC3 : création d'un compte bancaire pour un client existant (AGENT_GUICHET / ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('AGENT_GUICHET') or hasRole('ADMIN')")
    public BankAccountResponse createAccount(@RequestBody @Valid CreateBankAccountRequest request) {
        return bankAccountService.createAccount(request);
    }
}
