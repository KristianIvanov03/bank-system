package com.example.bank_system.service;

import com.example.bank_system.dto.auth.AuthResponse;
import com.example.bank_system.dto.auth.LoginRequest;
import com.example.bank_system.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
