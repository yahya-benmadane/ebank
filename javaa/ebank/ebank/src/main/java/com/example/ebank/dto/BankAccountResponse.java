package com.example.ebank.dto;

import com.example.ebank.enums.AccountStatus;

import java.math.BigDecimal;

public class BankAccountResponse {

    private Long id;
    private String rib;
    private BigDecimal balance;
    private AccountStatus status;
    private Long clientId;
    private String clientFullName;

    public BankAccountResponse() {
    }

    public BankAccountResponse(Long id, String rib, BigDecimal balance,
                               AccountStatus status, Long clientId, String clientFullName) {
        this.id = id;
        this.rib = rib;
        this.balance = balance;
        this.status = status;
        this.clientId = clientId;
        this.clientFullName = clientFullName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRib() {
        return rib;
    }

    public void setRib(String rib) {
        this.rib = rib;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getClientFullName() {
        return clientFullName;
    }

    public void setClientFullName(String clientFullName) {
        this.clientFullName = clientFullName;
    }
}
