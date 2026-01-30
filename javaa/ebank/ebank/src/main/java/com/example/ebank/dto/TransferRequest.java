package com.example.ebank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class TransferRequest {

    @NotBlank
    private String fromRib;

    @NotBlank
    private String toRib;

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    private String motif;

    public TransferRequest() {
    }

    public TransferRequest(String fromRib, String toRib, BigDecimal amount, String motif) {
        this.fromRib = fromRib;
        this.toRib = toRib;
        this.amount = amount;
        this.motif = motif;
    }

    public String getFromRib() {
        return fromRib;
    }

    public void setFromRib(String fromRib) {
        this.fromRib = fromRib;
    }

    public String getToRib() {
        return toRib;
    }

    public void setToRib(String toRib) {
        this.toRib = toRib;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
