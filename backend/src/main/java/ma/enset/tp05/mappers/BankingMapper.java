package ma.enset.tp05.mappers;

import ma.enset.tp05.dtos.*;
import ma.enset.tp05.entities.*;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class BankingMapper {

    public CustomerDTO toCustomerDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setCreatedBy(customer.getCreatedBy());
        return dto;
    }

    public Customer toCustomer(CustomerDTO dto) {
        return Customer.builder()
                .id(dto.getId())
                .name(dto.getName())
                .email(dto.getEmail())
                .build();
    }

    public BankAccountDTO toBankAccountDTO(BankAccount account) {
        BankAccountDTO dto = new BankAccountDTO();
        dto.setId(account.getId());
        dto.setAccountId(account.getAccountId());
        dto.setBalance(account.getBalance());
        dto.setStatus(account.getStatus());
        dto.setCustomerId(account.getCustomer().getId());
        dto.setCustomerName(account.getCustomer().getName());
        dto.setCreatedBy(account.getCreatedBy());
        if (account instanceof CurrentAccount current) {
            dto.setType("CURRENT");
            dto.setOverDraft(current.getOverDraft());
        } else if (account instanceof SavingAccount saving) {
            dto.setType("SAVING");
            dto.setInterestRate(saving.getInterestRate());
        }
        return dto;
    }

    public AccountOperationDTO toOperationDTO(AccountOperation operation) {
        AccountOperationDTO dto = new AccountOperationDTO();
        dto.setId(operation.getId());
        dto.setOperationDate(operation.getOperationDate());
        dto.setAmount(operation.getAmount());
        dto.setType(operation.getType());
        dto.setDescription(operation.getDescription());
        dto.setBankAccountId(operation.getBankAccount().getId());
        dto.setCreatedBy(operation.getCreatedBy());
        return dto;
    }

    public UserDTO toUserDTO(AppUser user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setEnabled(user.isEnabled());
        dto.setRoles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
        return dto;
    }
}
