package ma.enset.tp05.services;

import lombok.RequiredArgsConstructor;
import ma.enset.tp05.dtos.AccountOperationDTO;
import ma.enset.tp05.entities.AccountOperation;
import ma.enset.tp05.entities.BankAccount;
import ma.enset.tp05.entities.CurrentAccount;
import ma.enset.tp05.enums.AccountStatus;
import ma.enset.tp05.enums.OperationType;
import ma.enset.tp05.exceptions.BusinessException;
import ma.enset.tp05.exceptions.ResourceNotFoundException;
import ma.enset.tp05.mappers.BankingMapper;
import ma.enset.tp05.repositories.AccountOperationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountOperationService {

    private final AccountOperationRepository operationRepository;
    private final BankAccountService bankAccountService;
    private final BankingMapper mapper;

    public List<AccountOperationDTO> findByAccount(Long accountId, int page, int size) {
        BankAccount account = bankAccountService.getEntity(accountId);
        Page<AccountOperation> operations = operationRepository.findByBankAccount(account, PageRequest.of(page, size));
        return operations.stream().map(mapper::toOperationDTO).toList();
    }

    public AccountOperationDTO findById(Long id) {
        return mapper.toOperationDTO(getEntity(id));
    }

    public AccountOperationDTO create(AccountOperationDTO dto) {
        BankAccount account = bankAccountService.getEntity(dto.getBankAccountId());
        if (account.getStatus() != AccountStatus.ACTIVATED) {
            throw new BusinessException("Le compte doit etre active pour effectuer une operation");
        }
        if (dto.getType() == OperationType.DEBIT) {
            double minBalance = account instanceof CurrentAccount current ? -current.getOverDraft() : 0;
            if (account.getBalance() - dto.getAmount() < minBalance) {
                throw new BusinessException("Solde insuffisant pour le debit");
            }
            account.setBalance(account.getBalance() - dto.getAmount());
        } else {
            account.setBalance(account.getBalance() + dto.getAmount());
        }
        AccountOperation operation = AccountOperation.builder()
                .operationDate(LocalDateTime.now())
                .amount(dto.getAmount())
                .type(dto.getType())
                .description(dto.getDescription())
                .bankAccount(account)
                .build();
        return mapper.toOperationDTO(operationRepository.save(operation));
    }

    public AccountOperation getEntity(Long id) {
        return operationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Operation introuvable: " + id));
    }
}
