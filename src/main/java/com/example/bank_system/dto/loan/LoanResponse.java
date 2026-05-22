package com.example.bank_system.dto.loan;

import com.example.bank_system.enums.LoanProductType;
import com.example.bank_system.enums.LoanStatus;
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
public class LoanResponse {
    private Long id;
    private Long clientId;
    private Long loanProductId;
    private LoanProductType loanProductType;
    private BigDecimal amount;
    private Integer termMonths;
    private BigDecimal annualInterestRate;
    private LoanStatus status;
    private LocalDateTime createdAt;
}
