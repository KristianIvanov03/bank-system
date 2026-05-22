package com.example.bank_system.dto.repayment;

import com.example.bank_system.enums.InstallmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstallmentResponse {
    private Long id;
    private Long loanId;
    private Integer installmentNumber;
    private LocalDate dueDate;
    private BigDecimal totalPayment;
    private BigDecimal principalPart;
    private BigDecimal interestPart;
    private BigDecimal remainingPrincipal;
    private InstallmentStatus status;
    private LocalDateTime paidAt;
}
