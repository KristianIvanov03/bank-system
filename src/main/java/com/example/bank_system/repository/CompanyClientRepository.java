package com.example.bank_system.repository;

import com.example.bank_system.entity.CompanyClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyClientRepository extends JpaRepository<CompanyClient, Long> {

    boolean existsByEik(String eik);
}
