package com.example.ebank.services;

import com.example.ebank.dto.ClientResponse;
import com.example.ebank.dto.CreateClientRequest;
import java.util.List;
public interface ClientService {
    ClientResponse createClient(CreateClientRequest request);
    List<ClientResponse> getClients(String keyword);
}
