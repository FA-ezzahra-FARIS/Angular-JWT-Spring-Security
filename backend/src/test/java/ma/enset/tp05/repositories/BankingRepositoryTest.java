package ma.enset.tp05.repositories;

import ma.enset.tp05.entities.Customer;
import ma.enset.tp05.entities.CurrentAccount;
import ma.enset.tp05.entities.SavingAccount;
import ma.enset.tp05.enums.AccountStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ma.enset.tp05.config.JpaAuditingConfig;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
class BankingRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Test
    void shouldSaveCustomerAndAccounts() {
        Customer customer = customerRepository.save(
                Customer.builder().name("Youssef Alami").email("youssef@test.ma").build()
        );

        CurrentAccount current = new CurrentAccount();
        current.setAccountId("TEST-CURRENT-01");
        current.setBalance(1000);
        current.setOverDraft(500);
        current.setStatus(AccountStatus.CREATED);
        current.setCustomer(customer);

        SavingAccount saving = new SavingAccount();
        saving.setAccountId("TEST-SAVING-01");
        saving.setBalance(5000);
        saving.setInterestRate(2.0);
        saving.setStatus(AccountStatus.CREATED);
        saving.setCustomer(customer);

        bankAccountRepository.save(current);
        bankAccountRepository.save(saving);

        List<Customer> found = customerRepository.search("Youssef");
        assertThat(found).hasSize(1);
        assertThat(bankAccountRepository.findByCustomerId(customer.getId())).hasSize(2);
    }

    @Test
    void shouldFindCustomerByEmail() {
        customerRepository.save(Customer.builder().name("Sara").email("sara@test.ma").build());
        assertThat(customerRepository.findByEmail("sara@test.ma")).isPresent();
    }
}
