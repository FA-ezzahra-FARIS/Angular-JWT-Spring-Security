package ma.enset.tp05.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import ma.enset.tp05.enums.AccountStatus;

@Data
public class BankAccountDTO {
    private Long id;
    private String accountId;
    @PositiveOrZero
    private double balance;
    private AccountStatus status;
    @NotNull
    private Long customerId;
    private String customerName;
    @NotBlank
    private String type;
    private Double overDraft;
    private Double interestRate;
    private String createdBy;
}
