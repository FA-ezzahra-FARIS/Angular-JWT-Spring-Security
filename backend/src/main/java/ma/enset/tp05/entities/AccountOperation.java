package ma.enset.tp05.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.tp05.enums.OperationType;

import java.time.LocalDateTime;

@Entity
@Table(name = "account_operations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountOperation extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime operationDate;

    private double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OperationType type;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bank_account_id")
    private BankAccount bankAccount;
}
