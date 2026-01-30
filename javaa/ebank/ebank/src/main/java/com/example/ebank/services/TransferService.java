package com.example.ebank.services;

import com.example.ebank.dto.TransferRequest;
import com.example.ebank.dto.TransferResponse;

public interface TransferService {

    TransferResponse makeTransfer(String login, TransferRequest request);
}
