package com.example.bank_system.service.impl;

import com.example.bank_system.dto.client.ClientResponse;
import com.example.bank_system.dto.client.CreateClientRequest;
import com.example.bank_system.dto.client.UpdateClientRequest;
import com.example.bank_system.dto.profile.UpdateProfileRequest;
import com.example.bank_system.entity.*;
import com.example.bank_system.enums.ClientType;
import com.example.bank_system.enums.ProfileStatus;
import com.example.bank_system.enums.Role;
import com.example.bank_system.exception.DuplicateResourceException;
import com.example.bank_system.exception.ResourceNotFoundException;
import com.example.bank_system.exception.ValidationException;
import com.example.bank_system.mapper.ClientMapper;
import com.example.bank_system.repository.*;
import com.example.bank_system.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final IndividualClientRepository individualClientRepository;
    private final CompanyClientRepository companyClientRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ClientMapper clientMapper;

    @Override
    @Transactional
    public ClientResponse createClient(CreateClientRequest request) {
        validateRequest(request);

        Client client;
        if (request.getClientType() == ClientType.INDIVIDUAL) {
            if (individualClientRepository.existsByEgn(request.getEgn())) {
                throw new DuplicateResourceException("Client", "EGN", request.getEgn());
            }
            IndividualClient individual = new IndividualClient();
            individual.setFirstName(request.getFirstName());
            individual.setLastName(request.getLastName());
            individual.setEgn(request.getEgn());
            client = clientRepository.save(individual);
        } else {
            if (companyClientRepository.existsByEik(request.getEik())) {
                throw new DuplicateResourceException("Client", "EIK", request.getEik());
            }
            CompanyClient company = new CompanyClient();
            company.setCompanyName(request.getCompanyName());
            company.setEik(request.getEik());
            company.setRepresentativeName(request.getRepresentativeName());
            client = clientRepository.save(company);
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        String rawPassword = UUID.randomUUID().toString().substring(0, 10);
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(rawPassword))
                .role(Role.CLIENT)
                .enabled(true)
                .build();
        userRepository.save(user);

        ClientProfile profile = ClientProfile.builder()
                .client(client)
                .user(user)
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .status(ProfileStatus.ACTIVE)
                .build();
        clientProfileRepository.save(profile);

        return clientMapper.toResponse(client, profile, rawPassword);
    }

    @Override
    public List<ClientResponse> getAllClients() {
        return clientRepository.findAll().stream()
                .map(client -> {
                    ClientProfile profile = clientProfileRepository.findByClientId(client.getId()).orElse(null);
                    return clientMapper.toResponse(client, profile);
                })
                .toList();
    }

    @Override
    public ClientResponse getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        ClientProfile profile = clientProfileRepository.findByClientId(id).orElse(null);
        return clientMapper.toResponse(client, profile);
    }

    @Override
    @Transactional
    public ClientResponse updateClient(Long id, UpdateClientRequest request) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));

        if (client instanceof IndividualClient individual) {
            if (request.getFirstName() != null && !request.getFirstName().isBlank())
                individual.setFirstName(request.getFirstName());
            if (request.getLastName() != null && !request.getLastName().isBlank())
                individual.setLastName(request.getLastName());
        } else if (client instanceof CompanyClient company) {
            if (request.getCompanyName() != null && !request.getCompanyName().isBlank())
                company.setCompanyName(request.getCompanyName());
            if (request.getRepresentativeName() != null && !request.getRepresentativeName().isBlank())
                company.setRepresentativeName(request.getRepresentativeName());
        }
        clientRepository.save(client);

        ClientProfile profile = clientProfileRepository.findByClientId(id).orElse(null);
        if (profile != null) {
            if (request.getPhone() != null) profile.setPhone(request.getPhone());
            if (request.getAddress() != null) profile.setAddress(request.getAddress());
            clientProfileRepository.save(profile);
        }

        return clientMapper.toResponse(client, profile);
    }

    @Override
    @Transactional
    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));

        User user = null;
        if (client.getClientProfile() != null) {
            user = client.getClientProfile().getUser();
        }

        clientRepository.delete(client);

        if (user != null) {
            userRepository.delete(user);
        }
    }

    @Override
    public ClientResponse getMyProfile(Long userId) {
        ClientProfile profile = clientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ClientProfile not found for user " + userId));
        return clientMapper.toResponse(profile.getClient(), profile);
    }

    @Override
    @Transactional
    public ClientResponse updateMyProfile(Long userId, UpdateProfileRequest request) {
        ClientProfile profile = clientProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ClientProfile not found for user " + userId));

        if (request.getPhone() != null) profile.setPhone(request.getPhone());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        clientProfileRepository.save(profile);

        return clientMapper.toResponse(profile.getClient(), profile);
    }

    private void validateRequest(CreateClientRequest request) {
        if (request.getClientType() == ClientType.INDIVIDUAL) {
            if (request.getFirstName() == null || request.getFirstName().isBlank()) {
                throw new ValidationException("First name is required for INDIVIDUAL client");
            }
            if (request.getLastName() == null || request.getLastName().isBlank()) {
                throw new ValidationException("Last name is required for INDIVIDUAL client");
            }
            if (request.getEgn() == null || !request.getEgn().matches("\\d{10}")) {
                throw new ValidationException("EGN must be exactly 10 digits");
            }
        } else {
            if (request.getCompanyName() == null || request.getCompanyName().isBlank()) {
                throw new ValidationException("Company name is required for COMPANY client");
            }
            if (request.getEik() == null || !request.getEik().matches("\\d{9}|\\d{13}")) {
                throw new ValidationException("EIK must be 9 or 13 digits");
            }
            if (request.getRepresentativeName() == null || request.getRepresentativeName().isBlank()) {
                throw new ValidationException("Representative name is required for COMPANY client");
            }
        }
    }
}
