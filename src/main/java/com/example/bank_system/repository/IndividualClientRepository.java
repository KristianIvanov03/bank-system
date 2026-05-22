package com.example.bank_system.repository;

import com.example.bank_system.entity.IndividualClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IndividualClientRepository extends JpaRepository<IndividualClient, Long> {

    boolean existsByEgn(String egn);
}
