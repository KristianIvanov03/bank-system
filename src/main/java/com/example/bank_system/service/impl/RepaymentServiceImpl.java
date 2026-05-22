package com.example.bank_system.service.impl;

import com.example.bank_system.dto.repayment.InstallmentResponse;
import com.example.bank_system.entity.Loan;
import com.example.bank_system.entity.RepaymentInstallment;
import com.example.bank_system.enums.InstallmentStatus;
import com.example.bank_system.enums.LoanStatus;
import com.example.bank_system.exception.BusinessRuleException;
import com.example.bank_system.exception.ResourceNotFoundException;
import com.example.bank_system.mapper.InstallmentMapper;
import com.example.bank_system.repository.LoanRepository;
import com.example.bank_system.repository.RepaymentInstallmentRepository;
import com.example.bank_system.service.RepaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RepaymentServiceImpl implements RepaymentService {

    private final RepaymentInstallmentRepository installmentRepository;
    private final LoanRepository loanRepository;
    private final InstallmentMapper installmentMapper;

    @Override
    @Transactional
    public void generateRepaymentPlan(Loan loan) {
        BigDecimal principal = loan.getAmount();
        BigDecimal annualRate = loan.getAnnualInterestRate();
        int months = loan.getTermMonths();

        BigDecimal monthlyRate = annualRate
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);

        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRatePowNeg = BigDecimal.ONE.divide(
                onePlusRate.pow(months, new MathContext(15, RoundingMode.HALF_UP)),
                10, RoundingMode.HALF_UP
        );
        BigDecimal denominator = BigDecimal.ONE.subtract(onePlusRatePowNeg);

        BigDecimal annuityPayment;
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            annuityPayment = principal.divide(BigDecimal.valueOf(months), 4, RoundingMode.HALF_UP);
        } else {
            annuityPayment = principal.multiply(monthlyRate)
                    .divide(denominator, 4, RoundingMode.HALF_UP);
        }

        List<RepaymentInstallment> installments = new ArrayList<>();
        BigDecimal remainingPrincipal = principal;
        LocalDate dueDate = LocalDate.now().plusMonths(1);

        for (int i = 1; i <= months; i++) {
            BigDecimal interestPart = remainingPrincipal.multiply(monthlyRate)
                    .setScale(4, RoundingMode.HALF_UP);
            BigDecimal principalPart;

            if (i == months) {
                principalPart = remainingPrincipal;
                BigDecimal lastTotal = principalPart.add(interestPart).setScale(4, RoundingMode.HALF_UP);
                installments.add(RepaymentInstallment.builder()
                        .loan(loan).installmentNumber(i).dueDate(dueDate)
                        .totalPayment(lastTotal).principalPart(principalPart)
                        .interestPart(interestPart).remainingPrincipal(BigDecimal.ZERO)
                        .status(InstallmentStatus.PENDING).build());
            } else {
                principalPart = annuityPayment.subtract(interestPart).setScale(4, RoundingMode.HALF_UP);
                if (principalPart.compareTo(BigDecimal.ZERO) < 0) {
                    principalPart = BigDecimal.ZERO;
                }
                remainingPrincipal = remainingPrincipal.subtract(principalPart).setScale(4, RoundingMode.HALF_UP);

                installments.add(RepaymentInstallment.builder()
                        .loan(loan).installmentNumber(i).dueDate(dueDate)
                        .totalPayment(annuityPayment).principalPart(principalPart)
                        .interestPart(interestPart).remainingPrincipal(remainingPrincipal)
                        .status(InstallmentStatus.PENDING).build());
            }
            dueDate = dueDate.plusMonths(1);
        }

        installmentRepository.saveAll(installments);
    }

    @Override
    public List<InstallmentResponse> getRepaymentPlan(Long loanId) {
        if (!loanRepository.existsById(loanId)) {
            throw new ResourceNotFoundException("Loan", loanId);
        }
        return installmentRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId)
                .stream()
                .map(installmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public InstallmentResponse payInstallment(Long installmentId) {
        RepaymentInstallment installment = installmentRepository.findById(installmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Installment", installmentId));

        if (installment.getStatus() == InstallmentStatus.PAID) {
            throw new BusinessRuleException("Installment " + installmentId + " is already paid");
        }

        installment.setStatus(InstallmentStatus.PAID);
        installment.setPaidAt(LocalDateTime.now());
        installmentRepository.save(installment);

        Loan loan = installment.getLoan();
        long paidCount = installmentRepository.countByLoanIdAndStatus(loan.getId(), InstallmentStatus.PAID);
        long totalCount = installmentRepository.countByLoanId(loan.getId());

        if (paidCount == totalCount) {
            loan.setStatus(LoanStatus.PAID_OFF);
            loanRepository.save(loan);
        }

        return installmentMapper.toResponse(installment);
    }
}
