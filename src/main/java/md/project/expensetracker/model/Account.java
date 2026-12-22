package md.project.expensetracker.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {
    private UUID accountId;
    private String username;
    private String email;
    private String password;
    private Date createdAt;
    private Currency currency;
}
