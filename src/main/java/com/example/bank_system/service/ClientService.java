package com.example.bank_system.service;

import com.example.bank_system.dto.client.ClientResponse;
import com.example.bank_system.dto.client.CreateClientRequest;
import com.example.bank_system.dto.client.UpdateClientRequest;
import com.example.bank_system.dto.profile.UpdateProfileRequest;

import java.util.List;

public interface ClientService {

    ClientResponse createClient(CreateClientRequest request);

    List<ClientResponse> getAllClients();

    ClientResponse getClientById(Long id);

    ClientResponse updateClient(Long id, UpdateClientRequest request);

    void deleteClient(Long id);

    ClientResponse getMyProfile(Long userId);

    ClientResponse updateMyProfile(Long userId, UpdateProfileRequest request);
}
