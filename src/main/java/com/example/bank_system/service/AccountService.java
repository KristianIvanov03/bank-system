package com.example.bank_system.service;

import com.example.bank_system.dto.account.AccountResponse;
import com.example.bank_system.dto.account.CreateAccountRequest;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(CreateAccountRequest request);

    List<AccountResponse> getAllAccounts();

    List<AccountResponse> getAccountsByClient(Long clientId);

    AccountResponse closeAccount(Long accountId);

    AccountResponse getAccount(Long accountId);
}
