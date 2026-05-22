package com.example.bank_system.service.impl;

import com.example.bank_system.dto.loan.CreateLoanRequest;
import com.example.bank_system.dto.loan.LoanResponse;
import com.example.bank_system.entity.Client;
import com.example.bank_system.entity.Loan;
import com.example.bank_system.entity.LoanProduct;
import com.example.bank_system.enums.LoanStatus;
import com.example.bank_system.exception.BusinessRuleException;
import com.example.bank_system.exception.ResourceNotFoundException;
import com.example.bank_system.mapper.LoanMapper;
import com.example.bank_system.repository.ClientRepository;
import com.example.bank_system.repository.LoanProductRepository;
import com.example.bank_system.repository.LoanRepository;
import com.example.bank_system.service.LoanService;
import com.example.bank_system.service.RepaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final ClientRepository clientRepository;
    private final LoanProductRepository loanProductRepository;
    private final RepaymentService repaymentService;
    private final LoanMapper loanMapper;

    @Override
    @Transactional
    public LoanResponse createLoan(CreateLoanRequest request) {
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.getClientId()));

        LoanProduct product = loanProductRepository.findById(request.getLoanProductId())
                .orElseThrow(() -> new ResourceNotFoundException("LoanProduct", request.getLoanProductId()));

        if (request.getAmount().compareTo(product.getMaxAmount()) > 0) {
            throw new BusinessRuleException(
                    "Requested amount exceeds maximum allowed: " + product.getMaxAmount()
            );
        }

        if (request.getTermMonths() > product.getMaxTermMonths()) {
            throw new BusinessRuleException(
                    "Requested term exceeds maximum allowed: " + product.getMaxTermMonths() + " months"
            );
        }

        Loan loan = Loan.builder()
                .client(client)
                .loanProduct(product)
                .amount(request.getAmount())
                .termMonths(request.getTermMonths())
                .annualInterestRate(product.getInterestRate())
                .status(LoanStatus.ACTIVE)
                .build();

        loan = loanRepository.save(loan);
        repaymentService.generateRepaymentPlan(loan);

        return loanMapper.toResponse(loan);
    }

    @Override
    public List<LoanResponse> getAllLoans() {
        return loanRepository.findAll()
                .stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Override
    public List<LoanResponse> getLoansByClient(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResourceNotFoundException("Client", clientId);
        }
        return loanRepository.findByClientId(clientId)
                .stream()
                .map(loanMapper::toResponse)
                .toList();
    }

    @Override
    public LoanResponse getLoanById(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", loanId));
        return loanMapper.toResponse(loan);
    }
}
