package com.example.bank_system.repository;

import com.example.bank_system.entity.RepaymentInstallment;
import com.example.bank_system.enums.InstallmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepaymentInstallmentRepository extends JpaRepository<RepaymentInstallment, Long> {

    List<RepaymentInstallment> findByLoanIdOrderByInstallmentNumberAsc(Long loanId);

    long countByLoanIdAndStatus(Long loanId, InstallmentStatus status);

    long countByLoanId(Long loanId);
}
