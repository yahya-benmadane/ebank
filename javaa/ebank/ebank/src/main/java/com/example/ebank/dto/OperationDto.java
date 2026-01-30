package com.example.ebank.dto;

import com.example.ebank.enums.OperationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OperationDto {

    private Long id;
    private String label;
    private OperationType type;
    private BigDecimal amount;
    private LocalDateTime date;

    public OperationDto() {
    }

    public OperationDto(Long id, String label, OperationType type,
                        BigDecimal amount, LocalDateTime date) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.amount = amount;
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public OperationType getType() {
        return type;
    }

    public void setType(OperationType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
