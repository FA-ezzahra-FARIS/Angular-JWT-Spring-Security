package ma.enset.tp05.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import ma.enset.tp05.enums.OperationType;

import java.time.LocalDateTime;

@Data
public class AccountOperationDTO {
    private Long id;
    private LocalDateTime operationDate;
    @Positive
    private double amount;
    @NotNull
    private OperationType type;
    private String description;
    @NotNull
    private Long bankAccountId;
    private String createdBy;
}
