package md.project.expensetracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    private UUID transactionId;
    private UUID accountId;
    private BigDecimal amount;
    private TransactionType transactionType;
    private Category transactionCategory;
    private String description;
    private LocalDate transactionDate;
}
