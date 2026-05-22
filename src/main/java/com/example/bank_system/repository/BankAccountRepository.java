package com.example.bank_system.repository;

import com.example.bank_system.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    List<BankAccount> findByClientId(Long clientId);

    boolean existsByIban(String iban);
}
