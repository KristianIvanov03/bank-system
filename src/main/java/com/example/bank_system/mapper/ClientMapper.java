package com.example.bank_system.mapper;

import com.example.bank_system.dto.client.ClientResponse;
import com.example.bank_system.entity.Client;
import com.example.bank_system.entity.ClientProfile;
import com.example.bank_system.entity.CompanyClient;
import com.example.bank_system.entity.IndividualClient;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientResponse toResponse(Client client, ClientProfile profile, String generatedPassword) {
        String firstName = null, lastName = null, egn = null;
        String companyName = null, eik = null, representativeName = null;

        Client unproxied = (Client) Hibernate.unproxy(client);

        if (unproxied instanceof IndividualClient ind) {
            firstName = ind.getFirstName();
            lastName = ind.getLastName();
            egn = ind.getEgn();
        } else if (unproxied instanceof CompanyClient comp) {
            companyName = comp.getCompanyName();
            eik = comp.getEik();
            representativeName = comp.getRepresentativeName();
        }

        return new ClientResponse(
                client.getId(),
                client.getClientType(),
                firstName, lastName, egn,
                companyName, eik, representativeName,
                profile != null ? profile.getId() : null,
                profile != null ? profile.getEmail() : null,
                profile != null ? profile.getPhone() : null,
                profile != null ? profile.getAddress() : null,
                profile != null ? profile.getStatus() : null,
                profile != null ? profile.getCreatedAt() : null,
                generatedPassword
        );
    }

    public ClientResponse toResponse(Client client, ClientProfile profile) {
        return toResponse(client, profile, null);
    }
}
