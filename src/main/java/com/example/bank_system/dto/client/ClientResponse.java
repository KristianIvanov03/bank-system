package com.example.bank_system.dto.client;

import com.example.bank_system.enums.ClientType;
import com.example.bank_system.enums.ProfileStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientResponse {
    private Long id;
    private ClientType clientType;

    private String firstName;
    private String lastName;
    private String egn;

    private String companyName;
    private String eik;
    private String representativeName;

    private Long profileId;
    private String email;
    private String phone;
    private String address;
    private ProfileStatus status;
    private LocalDateTime createdAt;

    private String generatedPassword;
}
