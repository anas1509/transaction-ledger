package rs2.assignment.transaction_ledger.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import rs2.assignment.transaction_ledger.validator.signature.ValidIban;

import java.math.BigDecimal;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "transactions")
public class Transaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "amount")
    @Min(0)
    @NotNull
    private BigDecimal amount;

    @Column(name = "currency")
    @NotEmpty
    private String currency;

    @Column(name = "description")
    private String description;

    @Column(name = "counter_party_iban")
    @NotEmpty
    @ValidIban
    @Size(min = 15, max = 34)
    private String counterPartyIban;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
