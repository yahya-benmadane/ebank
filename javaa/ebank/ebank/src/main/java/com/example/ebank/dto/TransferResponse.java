package com.example.ebank.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransferResponse {

    private String fromRib;
    private String toRib;
    private BigDecimal amount;
    private String motif;
    private LocalDateTime date;
    private BigDecimal fromNewBalance;
    private BigDecimal toNewBalance;

    public TransferResponse() {
    }

    public TransferResponse(String fromRib, String toRib, BigDecimal amount,
                            String motif, LocalDateTime date,
                            BigDecimal fromNewBalance, BigDecimal toNewBalance) {
        this.fromRib = fromRib;
        this.toRib = toRib;
        this.amount = amount;
        this.motif = motif;
        this.date = date;
        this.fromNewBalance = fromNewBalance;
        this.toNewBalance = toNewBalance;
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

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public BigDecimal getFromNewBalance() {
        return fromNewBalance;
    }

    public void setFromNewBalance(BigDecimal fromNewBalance) {
        this.fromNewBalance = fromNewBalance;
    }

    public BigDecimal getToNewBalance() {
        return toNewBalance;
    }

    public void setToNewBalance(BigDecimal toNewBalance) {
        this.toNewBalance = toNewBalance;
    }
}
