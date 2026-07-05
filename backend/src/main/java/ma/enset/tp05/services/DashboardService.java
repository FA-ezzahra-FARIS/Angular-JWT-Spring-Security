package ma.enset.tp05.services;

import lombok.RequiredArgsConstructor;
import ma.enset.tp05.dtos.DashboardStatsDTO;
import ma.enset.tp05.entities.AccountOperation;
import ma.enset.tp05.entities.BankAccount;
import ma.enset.tp05.entities.CurrentAccount;
import ma.enset.tp05.entities.SavingAccount;
import ma.enset.tp05.enums.OperationType;
import ma.enset.tp05.repositories.AccountOperationRepository;
import ma.enset.tp05.repositories.BankAccountRepository;
import ma.enset.tp05.repositories.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository operationRepository;

    public DashboardStatsDTO getStats() {
        List<BankAccount> accounts = bankAccountRepository.findAll();
        List<AccountOperation> operations = operationRepository.findAll();

        long currentCount = accounts.stream().filter(CurrentAccount.class::isInstance).count();
        long savingCount = accounts.stream().filter(SavingAccount.class::isInstance).count();

        List<Map<String, Object>> accountsByType = List.of(
                Map.of("label", "Comptes courants", "value", currentCount),
                Map.of("label", "Comptes epargne", "value", savingCount)
        );

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        Map<String, Long> grouped = operations.stream()
                .collect(Collectors.groupingBy(
                        op -> op.getOperationDate().format(formatter),
                        TreeMap::new,
                        Collectors.counting()
                ));

        List<Map<String, Object>> operationsByMonth = grouped.entrySet().stream()
                .map(e -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("month", e.getKey());
                    item.put("count", e.getValue());
                    return item;
                })
                .toList();

        return new DashboardStatsDTO(
                customerRepository.count(),
                accounts.size(),
                operations.size(),
                accounts.stream().mapToDouble(BankAccount::getBalance).sum(),
                operationRepository.countByType(OperationType.DEBIT),
                operationRepository.countByType(OperationType.CREDIT),
                accountsByType,
                operationsByMonth
        );
    }
}
