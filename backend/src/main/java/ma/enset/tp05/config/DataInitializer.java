package ma.enset.tp05.config;

import lombok.RequiredArgsConstructor;
import ma.enset.tp05.entities.*;
import ma.enset.tp05.enums.AccountStatus;
import ma.enset.tp05.enums.OperationType;
import ma.enset.tp05.enums.RoleName;
import ma.enset.tp05.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository operationRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initData() {
        return args -> {
            if (roleRepository.count() > 0) {
                return;
            }
            Role adminRole = roleRepository.save(Role.builder().name(RoleName.ADMIN.name()).build());
            Role userRole = roleRepository.save(Role.builder().name(RoleName.USER.name()).build());

            AppUser admin = AppUser.builder()
                    .username("admin")
                    .email("admin@bank.ma")
                    .password(passwordEncoder.encode("admin"))
                    .enabled(true)
                    .roles(java.util.Set.of(adminRole, userRole))
                    .build();
            AppUser user = AppUser.builder()
                    .username("user")
                    .email("user@bank.ma")
                    .password(passwordEncoder.encode("user"))
                    .enabled(true)
                    .roles(java.util.Set.of(userRole))
                    .build();
            appUserRepository.save(admin);
            appUserRepository.save(user);

            Customer c1 = customerRepository.save(Customer.builder().name("Ahmed Benali").email("ahmed@mail.ma").build());
            Customer c2 = customerRepository.save(Customer.builder().name("Fatima Zahra").email("fatima@mail.ma").build());

            CurrentAccount ca = new CurrentAccount();
            ca.setAccountId("ACC-CURRENT-001");
            ca.setBalance(15000);
            ca.setOverDraft(2000);
            ca.setStatus(AccountStatus.ACTIVATED);
            ca.setCustomer(c1);

            SavingAccount sa = new SavingAccount();
            sa.setAccountId("ACC-SAVING-001");
            sa.setBalance(50000);
            sa.setInterestRate(3.5);
            sa.setStatus(AccountStatus.ACTIVATED);
            sa.setCustomer(c2);

            bankAccountRepository.save(ca);
            bankAccountRepository.save(sa);

            operationRepository.save(AccountOperation.builder()
                    .operationDate(LocalDateTime.now().minusDays(2))
                    .amount(5000)
                    .type(OperationType.CREDIT)
                    .description("Depot initial")
                    .bankAccount(ca)
                    .build());
            operationRepository.save(AccountOperation.builder()
                    .operationDate(LocalDateTime.now().minusDays(1))
                    .amount(1200)
                    .type(OperationType.DEBIT)
                    .description("Paiement facture")
                    .bankAccount(ca)
                    .build());
        };
    }
}
