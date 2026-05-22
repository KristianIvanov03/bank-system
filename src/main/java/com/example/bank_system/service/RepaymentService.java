package com.example.bank_system.service;

import com.example.bank_system.dto.repayment.InstallmentResponse;
import com.example.bank_system.entity.Loan;

import java.util.List;

public interface RepaymentService {

    void generateRepaymentPlan(Loan loan);

    List<InstallmentResponse> getRepaymentPlan(Long loanId);

    InstallmentResponse payInstallment(Long installmentId);
}
