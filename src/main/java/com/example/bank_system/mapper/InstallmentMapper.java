package com.example.bank_system.mapper;

import com.example.bank_system.dto.repayment.InstallmentResponse;
import com.example.bank_system.entity.RepaymentInstallment;
import org.springframework.stereotype.Component;

@Component
public class InstallmentMapper {

    public InstallmentResponse toResponse(RepaymentInstallment installment) {
        return new InstallmentResponse(
                installment.getId(),
                installment.getLoan().getId(),
                installment.getInstallmentNumber(),
                installment.getDueDate(),
                installment.getTotalPayment(),
                installment.getPrincipalPart(),
                installment.getInterestPart(),
                installment.getRemainingPrincipal(),
                installment.getStatus(),
                installment.getPaidAt()
        );
    }
}
