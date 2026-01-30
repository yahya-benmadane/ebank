package com.example.ebank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreateBankAccountRequest {

    @NotBlank
    private String rib;

    @NotBlank
    private String clientIdentityNumber; // numéro d'identité du client (CIN, CNE...)

    @NotNull
    private BigDecimal initialBalance;

    public CreateBankAccountRequest() {
    }

    public CreateBankAccountRequest(String rib, String clientIdentityNumber, BigDecimal initialBalance) {
        this.rib = rib;
        this.clientIdentityNumber = clientIdentityNumber;
        this.initialBalance = initialBalance;
    }

    public String getRib() {
        return rib;
    }

    public void setRib(String rib) {
        this.rib = rib;
    }

    public String getClientIdentityNumber() {
        return clientIdentityNumber;
    }

    public void setClientIdentityNumber(String clientIdentityNumber) {
        this.clientIdentityNumber = clientIdentityNumber;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }
}
