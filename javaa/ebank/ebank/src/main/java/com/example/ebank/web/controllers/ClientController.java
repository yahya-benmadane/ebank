package com.example.ebank.web.controllers;

import com.example.ebank.dto.ClientResponse;
import com.example.ebank.dto.CreateClientRequest;
import com.example.ebank.services.ClientService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:4200"})
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    @PreAuthorize("hasRole('AGENT_GUICHET') or hasRole('ADMIN')")
    public ClientResponse createClient(@RequestBody @Valid CreateClientRequest request) {
        return clientService.createClient(request);
    }

    // 🔥 Liste des clients (avec recherche par mot clé optionnelle)
    @GetMapping
    @PreAuthorize("hasRole('AGENT_GUICHET') or hasRole('ADMIN')")
    public List<ClientResponse> getClients(
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        return clientService.getClients(keyword);
    }
}
