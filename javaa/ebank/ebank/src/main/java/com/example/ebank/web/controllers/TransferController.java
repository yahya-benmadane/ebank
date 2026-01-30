package com.example.ebank.web.controllers;

import com.example.ebank.dto.TransferRequest;
import com.example.ebank.dto.TransferResponse;
import com.example.ebank.services.TransferService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4200"})
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public TransferResponse makeTransfer(
            @Valid @RequestBody TransferRequest request,
            Authentication authentication
    ) {
        String login = authentication.getName();
        return transferService.makeTransfer(login, request);
    }
}
