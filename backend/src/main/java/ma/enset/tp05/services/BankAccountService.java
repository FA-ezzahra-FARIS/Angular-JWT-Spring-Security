package ma.enset.tp05.services;

import lombok.RequiredArgsConstructor;
import ma.enset.tp05.dtos.BankAccountDTO;
import ma.enset.tp05.entities.BankAccount;
import ma.enset.tp05.entities.CurrentAccount;
import ma.enset.tp05.entities.Customer;
import ma.enset.tp05.entities.SavingAccount;
import ma.enset.tp05.enums.AccountStatus;
import ma.enset.tp05.exceptions.ResourceNotFoundException;
import ma.enset.tp05.mappers.BankingMapper;
import ma.enset.tp05.repositories.BankAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final CustomerService customerService;
    private final BankingMapper mapper;

    public List<BankAccountDTO> findAll() {
        return bankAccountRepository.findAll().stream().map(mapper::toBankAccountDTO).toList();
    }

    public List<BankAccountDTO> findByCustomer(Long customerId) {
        return bankAccountRepository.findByCustomerId(customerId).stream().map(mapper::toBankAccountDTO).toList();
    }

    public List<BankAccountDTO> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return bankAccountRepository.searchByAccountId(keyword).stream().map(mapper::toBankAccountDTO).toList();
    }

    public BankAccountDTO findById(Long id) {
        return mapper.toBankAccountDTO(getEntity(id));
    }

    public BankAccountDTO create(BankAccountDTO dto) {
        Customer customer = customerService.getEntity(dto.getCustomerId());
        BankAccount account = switch (dto.getType().toUpperCase()) {
            case "CURRENT" -> {
                CurrentAccount current = new CurrentAccount();
                current.setOverDraft(dto.getOverDraft() != null ? dto.getOverDraft() : 0);
                yield current;
            }
            case "SAVING" -> {
                SavingAccount saving = new SavingAccount();
                saving.setInterestRate(dto.getInterestRate() != null ? dto.getInterestRate() : 2.5);
                yield saving;
            }
            default -> throw new IllegalArgumentException("Type de compte invalide: " + dto.getType());
        };
        account.setAccountId(generateAccountId());
        account.setBalance(dto.getBalance());
        account.setStatus(AccountStatus.CREATED);
        account.setCustomer(customer);
        return mapper.toBankAccountDTO(bankAccountRepository.save(account));
    }

    public BankAccountDTO updateStatus(Long id, AccountStatus status) {
        BankAccount account = getEntity(id);
        account.setStatus(status);
        return mapper.toBankAccountDTO(bankAccountRepository.save(account));
    }

    public void delete(Long id) {
        bankAccountRepository.delete(getEntity(id));
    }

    public BankAccount getEntity(Long id) {
        return bankAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable: " + id));
    }

    private String generateAccountId() {
        return UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }
}
