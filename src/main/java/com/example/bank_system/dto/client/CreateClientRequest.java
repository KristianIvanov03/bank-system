package com.example.bank_system.dto.client;

import com.example.bank_system.enums.ClientType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateClientRequest {

    @NotNull(message = "Client type is required")
    private ClientType clientType;

    private String firstName;
    private String lastName;

    @Pattern(regexp = "\\d{10}", message = "EGN must be exactly 10 digits")
    private String egn;

    private String companyName;

    @Pattern(regexp = "\\d{9}|\\d{13}", message = "EIK must be 9 or 13 digits")
    private String eik;

    private String representativeName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    private String phone;

    private String address;
}
