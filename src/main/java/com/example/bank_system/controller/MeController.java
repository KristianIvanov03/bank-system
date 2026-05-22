package com.example.bank_system.controller;

import com.example.bank_system.dto.account.AccountResponse;
import com.example.bank_system.dto.client.ClientResponse;
import com.example.bank_system.dto.loan.LoanResponse;
import com.example.bank_system.dto.profile.UpdateProfileRequest;
import com.example.bank_system.dto.repayment.InstallmentResponse;
import com.example.bank_system.entity.User;
import com.example.bank_system.exception.ResourceNotFoundException;
import com.example.bank_system.repository.ClientProfileRepository;
import com.example.bank_system.service.AccountService;
import com.example.bank_system.service.ClientService;
import com.example.bank_system.service.LoanService;
import com.example.bank_system.service.RepaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
@Tag(name = "Me", description = "Client self-service endpoints")
@SecurityRequirement(name = "bearerAuth")
public class MeController {

    private final ClientService clientService;
    private final AccountService accountService;
    private final LoanService loanService;
    private final RepaymentService repaymentService;
    private final ClientProfileRepository clientProfileRepository;

    @GetMapping("/profile")
    @Operation(summary = "My profile")
    public ResponseEntity<ClientResponse> getMyProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(clientService.getMyProfile(user.getId()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update my profile")
    public ResponseEntity<ClientResponse> updateMyProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(clientService.updateMyProfile(user.getId(), request));
    }

    @GetMapping("/accounts")
    @Operation(summary = "My accounts")
    public ResponseEntity<List<AccountResponse>> getMyAccounts(@AuthenticationPrincipal User user) {
        Long clientId = getClientIdForUser(user.getId());
        return ResponseEntity.ok(accountService.getAccountsByClient(clientId));
    }

    @GetMapping("/loans")
    @Operation(summary = "My loans")
    public ResponseEntity<List<LoanResponse>> getMyLoans(@AuthenticationPrincipal User user) {
        Long clientId = getClientIdForUser(user.getId());
        return ResponseEntity.ok(loanService.getLoansByClient(clientId));
    }

    @GetMapping("/loans/{loanId}")
    @Operation(summary = "My loan details")
    public ResponseEntity<LoanResponse> getMyLoan(
            @AuthenticationPrincipal User user,
            @PathVariable Long loanId) {
        Long clientId = getClientIdForUser(user.getId());
        LoanResponse loan = loanService.getLoanById(loanId);
        if (!loan.getClientId().equals(clientId)) {
            throw new com.example.bank_system.exception.UnauthorizedException("Access denied to this loan");
        }
        return ResponseEntity.ok(loan);
    }

    @GetMapping("/loans/{loanId}/repayment-plan")
    @Operation(summary = "My loan repayment plan")
    public ResponseEntity<List<InstallmentResponse>> getMyRepaymentPlan(
            @AuthenticationPrincipal User user,
            @PathVariable Long loanId) {
        Long clientId = getClientIdForUser(user.getId());
        LoanResponse loan = loanService.getLoanById(loanId);
        if (!loan.getClientId().equals(clientId)) {
            throw new com.example.bank_system.exception.UnauthorizedException("Access denied to this loan");
        }
        return ResponseEntity.ok(repaymentService.getRepaymentPlan(loanId));
    }

    private Long getClientIdForUser(Long userId) {
        return clientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ClientProfile not found for user " + userId))
                .getClient()
                .getId();
    }
}
