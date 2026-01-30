package com.example.ebank.web.controllers;

import com.example.ebank.dto.ClientDashboardResponse;
import com.example.ebank.services.ClientDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4200"})
public class ClientDashboardController {

    private final ClientDashboardService clientDashboardService;

    public ClientDashboardController(ClientDashboardService clientDashboardService) {
        this.clientDashboardService = clientDashboardService;
    }

    // UC4 : tableau de bord client
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('CLIENT')")
    public ClientDashboardResponse getDashboard(
            @RequestParam(name = "accountRib", required = false) String accountRib,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Authentication authentication
    ) {
        String login = authentication.getName();
        return clientDashboardService.getDashboard(login, accountRib, page, size);
    }
}
