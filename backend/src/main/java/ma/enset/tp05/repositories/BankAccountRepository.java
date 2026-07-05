package ma.enset.tp05.repositories;

import ma.enset.tp05.entities.BankAccount;
import ma.enset.tp05.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    Optional<BankAccount> findByAccountId(String accountId);

    List<BankAccount> findByCustomer(Customer customer);

    List<BankAccount> findByCustomerId(Long customerId);

    @Query("SELECT b FROM BankAccount b WHERE b.accountId LIKE CONCAT('%', :keyword, '%')")
    List<BankAccount> searchByAccountId(@Param("keyword") String keyword);
}
