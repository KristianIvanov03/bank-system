package com.example.bank_system.mapper;

import com.example.bank_system.dto.account.AccountResponse;
import com.example.bank_system.entity.BankAccount;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(BankAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getIban(),
                account.getBalance(),
                account.getStatus(),
                account.getClient().getId(),
                account.getCreatedAt()
        );
    }
}
