package com.example.bank_system.controller;

import com.example.bank_system.dto.loan.CreateLoanRequest;
import com.example.bank_system.dto.loan.LoanResponse;
import com.example.bank_system.dto.repayment.InstallmentResponse;
import com.example.bank_system.service.LoanService;
import com.example.bank_system.service.RepaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@Tag(name = "Loans", description = "Loan management")
@SecurityRequirement(name = "bearerAuth")
public class LoanController {

    private final LoanService loanService;
    private final RepaymentService repaymentService;

    @PostMapping
    @Operation(summary = "Issue a loan (ADMIN, EMPLOYEE)")
    public ResponseEntity<LoanResponse> createLoan(@Valid @RequestBody CreateLoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.createLoan(request));
    }

    @GetMapping
    @Operation(summary = "List all loans (ADMIN, EMPLOYEE)")
    public ResponseEntity<List<LoanResponse>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Loans by client (ADMIN, EMPLOYEE)")
    public ResponseEntity<List<LoanResponse>> getLoansByClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(loanService.getLoansByClient(clientId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Loan details (ADMIN, EMPLOYEE)")
    public ResponseEntity<LoanResponse> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @GetMapping("/{id}/repayment-plan")
    @Operation(summary = "Repayment plan (ADMIN, EMPLOYEE)")
    public ResponseEntity<List<InstallmentResponse>> getRepaymentPlan(@PathVariable Long id) {
        return ResponseEntity.ok(repaymentService.getRepaymentPlan(id));
    }
}
