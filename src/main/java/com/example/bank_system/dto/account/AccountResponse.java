package com.example.bank_system.dto.account;

import com.example.bank_system.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponse {
    private Long id;
    private String iban;
    private BigDecimal balance;
    private AccountStatus status;
    private Long clientId;
    private LocalDateTime createdAt;
}
