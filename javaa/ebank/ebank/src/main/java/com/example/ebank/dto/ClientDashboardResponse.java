package com.example.ebank.dto;

import java.util.List;

public class ClientDashboardResponse {

    private List<AccountSummaryDto> accounts;
    private String selectedAccountRib;
    private OperationsPageDto operations;

    public ClientDashboardResponse() {
    }

    public ClientDashboardResponse(List<AccountSummaryDto> accounts,
                                   String selectedAccountRib,
                                   OperationsPageDto operations) {
        this.accounts = accounts;
        this.selectedAccountRib = selectedAccountRib;
        this.operations = operations;
    }

    public List<AccountSummaryDto> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<AccountSummaryDto> accounts) {
        this.accounts = accounts;
    }

    public String getSelectedAccountRib() {
        return selectedAccountRib;
    }

    public void setSelectedAccountRib(String selectedAccountRib) {
        this.selectedAccountRib = selectedAccountRib;
    }

    public OperationsPageDto getOperations() {
        return operations;
    }

    public void setOperations(OperationsPageDto operations) {
        this.operations = operations;
    }
}
