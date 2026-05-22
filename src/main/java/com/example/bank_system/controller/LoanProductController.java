package com.example.bank_system.controller;

import com.example.bank_system.dto.loanproduct.LoanProductResponse;
import com.example.bank_system.entity.LoanProduct;
import com.example.bank_system.repository.LoanProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loan-products")
@RequiredArgsConstructor
@Tag(name = "Loan Products", description = "Loan products")
@SecurityRequirement(name = "bearerAuth")
public class LoanProductController {

    private final LoanProductRepository loanProductRepository;

    @GetMapping
    @Operation(summary = "List all loan products")
    public ResponseEntity<List<LoanProductResponse>> getAllLoanProducts() {
        List<LoanProductResponse> products = loanProductRepository.findAll()
                .stream()
                .map(p -> new LoanProductResponse(
                        p.getId(),
                        p.getType(),
                        p.getInterestRate(),
                        p.getMaxAmount(),
                        p.getMaxTermMonths()
                ))
                .toList();
        return ResponseEntity.ok(products);
    }
}
