package com.example.bank_system.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@DiscriminatorValue("COMPANY")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyClient extends Client {

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "eik", unique = true)
    private String eik;

    @Column(name = "representative_name")
    private String representativeName;
}
