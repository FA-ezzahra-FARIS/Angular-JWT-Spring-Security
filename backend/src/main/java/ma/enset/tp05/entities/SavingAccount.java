package ma.enset.tp05.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("SAVING")
@Getter
@Setter
@NoArgsConstructor
public class SavingAccount extends BankAccount {

    private double interestRate;
}
