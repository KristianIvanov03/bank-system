package com.example.bank_system.mapper;

import com.example.bank_system.dto.loan.LoanResponse;
import com.example.bank_system.entity.Loan;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    public LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getClient().getId(),
                loan.getLoanProduct().getId(),
                loan.getLoanProduct().getType(),
                loan.getAmount(),
                loan.getTermMonths(),
                loan.getAnnualInterestRate(),
                loan.getStatus(),
                loan.getCreatedAt()
        );
    }
}
