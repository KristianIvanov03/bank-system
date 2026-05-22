package com.example.bank_system.service.impl;

import com.example.bank_system.dto.account.AccountResponse;
import com.example.bank_system.dto.account.CreateAccountRequest;
import com.example.bank_system.entity.BankAccount;
import com.example.bank_system.entity.Client;
import com.example.bank_system.enums.AccountStatus;
import com.example.bank_system.exception.BusinessRuleException;
import com.example.bank_system.exception.ResourceNotFoundException;
import com.example.bank_system.mapper.AccountMapper;
import com.example.bank_system.repository.BankAccountRepository;
import com.example.bank_system.repository.ClientRepository;
import com.example.bank_system.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final BankAccountRepository bankAccountRepository;
    private final ClientRepository clientRepository;
    private final AccountMapper accountMapper;

    @Override
    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.getClientId()));

        String iban = generateUniqueIban();

        BankAccount account = BankAccount.builder()
                .iban(iban)
                .balance(request.getInitialBalance())
                .status(AccountStatus.ACTIVE)
                .client(client)
                .build();

        return accountMapper.toResponse(bankAccountRepository.save(account));
    }

    @Override
    public List<AccountResponse> getAllAccounts() {
        return bankAccountRepository.findAll()
                .stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    @Override
    public List<AccountResponse> getAccountsByClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResourceNotFoundException("Client", clientId);
        }
        return bankAccountRepository.findByClientId(clientId)
                .stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AccountResponse closeAccount(Long accountId) {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", accountId));

        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new BusinessRuleException("Account is already closed");
        }

        account.setStatus(AccountStatus.CLOSED);
        return accountMapper.toResponse(bankAccountRepository.save(account));
    }

    @Override
    public AccountResponse getAccount(Long accountId) {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", accountId));
        return accountMapper.toResponse(account);
    }

    private String generateUniqueIban() {
        String iban;
        do {
            iban = generateIban();
        } while (bankAccountRepository.existsByIban(iban));
        return iban;
    }

    private String generateIban() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder("BG");
        for (int i = 0; i < 20; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
