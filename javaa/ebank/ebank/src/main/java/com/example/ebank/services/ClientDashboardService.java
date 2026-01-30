package com.example.ebank.services;

import com.example.ebank.dto.ClientDashboardResponse;

public interface ClientDashboardService {

    ClientDashboardResponse getDashboard(String login, String accountRib, int page, int size);
}
