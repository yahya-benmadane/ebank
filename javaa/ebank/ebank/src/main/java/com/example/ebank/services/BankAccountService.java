package com.example.ebank.services;

import com.example.ebank.dto.BankAccountResponse;
import com.example.ebank.dto.CreateBankAccountRequest;

public interface BankAccountService {

    BankAccountResponse createAccount(CreateBankAccountRequest request);
}
