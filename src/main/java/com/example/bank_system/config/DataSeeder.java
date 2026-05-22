package com.example.bank_system.config;

import com.example.bank_system.entity.*;
import com.example.bank_system.enums.*;
import com.example.bank_system.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final ClientProfileRepository clientProfileRepository;
    private final BankAccountRepository bankAccountRepository;
    private final LoanProductRepository loanProductRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedLoanProducts();
        seedUsers();
        seedClients();
    }

    private void seedLoanProducts() {
        if (loanProductRepository.count() > 0) return;

        LoanProduct consumer = LoanProduct.builder()
                .type(LoanProductType.CONSUMER)
                .interestRate(new BigDecimal("8.50"))
                .maxAmount(new BigDecimal("50000.00"))
                .maxTermMonths(84)
                .build();

        LoanProduct mortgage = LoanProduct.builder()
                .type(LoanProductType.MORTGAGE)
                .interestRate(new BigDecimal("4.20"))
                .maxAmount(new BigDecimal("500000.00"))
                .maxTermMonths(360)
                .build();

        loanProductRepository.save(consumer);
        loanProductRepository.save(mortgage);
        log.info("Loan products seeded.");
    }

    private void seedUsers() {
        if (userRepository.existsByEmail("admin@bank.bg")) return;

        User admin = User.builder()
                .email("admin@bank.bg")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .enabled(true)
                .build();
        userRepository.save(admin);

        User employee = User.builder()
                .email("employee@bank.bg")
                .password(passwordEncoder.encode("employee123"))
                .role(Role.EMPLOYEE)
                .enabled(true)
                .build();
        userRepository.save(employee);

        log.info("Admin and Employee users seeded.");
    }

    private void seedClients() {
        if (clientRepository.count() > 0) return;

        User clientUser1 = User.builder()
                .email("ivan.petrov@mail.bg")
                .password(passwordEncoder.encode("client123"))
                .role(Role.CLIENT)
                .enabled(true)
                .build();
        userRepository.save(clientUser1);

        IndividualClient individual = new IndividualClient();
        individual.setFirstName("Ivan");
        individual.setLastName("Petrov");
        individual.setEgn("9001011234");
        clientRepository.save(individual);

        ClientProfile profile1 = ClientProfile.builder()
                .client(individual)
                .user(clientUser1)
                .email("ivan.petrov@mail.bg")
                .phone("0888123456")
                .address("Sofia, 1 Vitosha St")
                .status(ProfileStatus.ACTIVE)
                .build();
        clientProfileRepository.save(profile1);

        BankAccount account1 = BankAccount.builder()
                .iban("BG12BNBG96611020345678")
                .balance(new BigDecimal("5000.00"))
                .status(AccountStatus.ACTIVE)
                .client(individual)
                .build();
        bankAccountRepository.save(account1);

        User clientUser2 = User.builder()
                .email("office@techcorp.bg")
                .password(passwordEncoder.encode("client456"))
                .role(Role.CLIENT)
                .enabled(true)
                .build();
        userRepository.save(clientUser2);

        CompanyClient company = new CompanyClient();
        company.setCompanyName("TechCorp Ltd");
        company.setEik("123456789");
        company.setRepresentativeName("Georgi Ivanov");
        clientRepository.save(company);

        ClientProfile profile2 = ClientProfile.builder()
                .client(company)
                .user(clientUser2)
                .email("office@techcorp.bg")
                .phone("0888654321")
                .address("Plovdiv, 45 Bulgaria Blvd")
                .status(ProfileStatus.ACTIVE)
                .build();
        clientProfileRepository.save(profile2);

        BankAccount account2 = BankAccount.builder()
                .iban("BG34BNBG96611020987654")
                .balance(new BigDecimal("25000.00"))
                .status(AccountStatus.ACTIVE)
                .client(company)
                .build();
        bankAccountRepository.save(account2);

        log.info("Sample clients, profiles and accounts seeded.");
    }
}
