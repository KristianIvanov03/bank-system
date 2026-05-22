package com.example.bank_system.dto.loanproduct;

import com.example.bank_system.enums.LoanProductType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanProductResponse {
    private Long id;
    private LoanProductType type;
    private BigDecimal interestRate;
    private BigDecimal maxAmount;
    private Integer maxTermMonths;
}
