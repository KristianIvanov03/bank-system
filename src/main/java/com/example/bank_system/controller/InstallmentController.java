package com.example.bank_system.controller;

import com.example.bank_system.dto.repayment.InstallmentResponse;
import com.example.bank_system.service.RepaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/installments")
@RequiredArgsConstructor
@Tag(name = "Installments", description = "Installment management")
@SecurityRequirement(name = "bearerAuth")
public class InstallmentController {

    private final RepaymentService repaymentService;

    @PatchMapping("/{id}/pay")
    @Operation(summary = "Mark installment as paid (ADMIN, EMPLOYEE)")
    public ResponseEntity<InstallmentResponse> payInstallment(@PathVariable Long id) {
        return ResponseEntity.ok(repaymentService.payInstallment(id));
    }
}
