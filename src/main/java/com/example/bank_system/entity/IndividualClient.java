package com.example.bank_system.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@DiscriminatorValue("INDIVIDUAL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IndividualClient extends Client {

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "egn", unique = true)
    private String egn;
}
