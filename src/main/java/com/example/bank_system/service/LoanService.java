package com.example.bank_system.service;

import com.example.bank_system.dto.loan.CreateLoanRequest;
import com.example.bank_system.dto.loan.LoanResponse;

import java.util.List;

public interface LoanService {

    LoanResponse createLoan(CreateLoanRequest request);

    List<LoanResponse> getAllLoans();

    List<LoanResponse> getLoansByClient(Long clientId);

    LoanResponse getLoanById(Long loanId);
}
