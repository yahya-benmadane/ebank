package com.example.ebank.dto;

import com.example.ebank.enums.AccountStatus;

import java.math.BigDecimal;

public class AccountSummaryDto {

    private Long id;
    private String rib;
    private BigDecimal balance;
    private AccountStatus status;
    private boolean defaultAccount;

    public AccountSummaryDto() {
    }

    public AccountSummaryDto(Long id, String rib, BigDecimal balance,
                             AccountStatus status, boolean defaultAccount) {
        this.id = id;
        this.rib = rib;
        this.balance = balance;
        this.status = status;
        this.defaultAccount = defaultAccount;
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

    public boolean isDefaultAccount() {
        return defaultAccount;
    }

    public void setDefaultAccount(boolean defaultAccount) {
        this.defaultAccount = defaultAccount;
    }
}
