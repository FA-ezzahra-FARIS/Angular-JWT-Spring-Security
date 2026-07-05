package ma.enset.tp05.repositories;

import ma.enset.tp05.entities.AccountOperation;
import ma.enset.tp05.entities.BankAccount;
import ma.enset.tp05.enums.OperationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {

    List<AccountOperation> findByBankAccountIdOrderByOperationDateDesc(Long bankAccountId);

    Page<AccountOperation> findByBankAccount(BankAccount bankAccount, Pageable pageable);

    long countByType(OperationType type);
}
