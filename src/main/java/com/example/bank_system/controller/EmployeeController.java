package com.example.bank_system.controller;

import com.example.bank_system.dto.auth.RegisterRequest;
import com.example.bank_system.dto.user.UserResponse;
import com.example.bank_system.enums.Role;
import com.example.bank_system.exception.ResourceNotFoundException;
import com.example.bank_system.repository.UserRepository;
import com.example.bank_system.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management (ADMIN only)")
public class EmployeeController {

    private final UserRepository userRepository;
    private final AuthService authService;

    @GetMapping
    @Operation(summary = "List all employees")
    public ResponseEntity<List<UserResponse>> getAllEmployees() {
        List<UserResponse> employees = userRepository.findByRole(Role.EMPLOYEE)
                .stream()
                .map(u -> UserResponse.builder()
                        .id(u.getId())
                        .email(u.getEmail())
                        .role(u.getRole())
                        .enabled(u.isEnabled())
                        .createdAt(u.getCreatedAt())
                        .build())
                .toList();
        return ResponseEntity.ok(employees);
    }

    @PostMapping
    @Operation(summary = "Create a new employee")
    public ResponseEntity<UserResponse> createEmployee(@Valid @RequestBody RegisterRequest request) {
        request.setRole(Role.EMPLOYEE);
        authService.register(request);
        return userRepository.findByEmail(request.getEmail())
                .map(u -> ResponseEntity.status(HttpStatus.CREATED).body(
                        UserResponse.builder()
                                .id(u.getId())
                                .email(u.getEmail())
                                .role(u.getRole())
                                .enabled(u.isEnabled())
                                .createdAt(u.getCreatedAt())
                                .build()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found after creation"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        userRepository.findById(id).ifPresentOrElse(
                userRepository::delete,
                () -> { throw new ResourceNotFoundException("Employee", id); }
        );
        return ResponseEntity.noContent().build();
    }
}
