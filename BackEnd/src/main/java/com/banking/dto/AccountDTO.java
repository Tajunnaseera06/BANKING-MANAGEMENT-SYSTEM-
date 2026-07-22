package com.banking.dto;

import com.banking.enums.AccountStatus;
import com.banking.enums.AccountType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDTO {

    private Long id;

    private String accountNumber;

    @NotNull(message = "{account.balance.required}")
    @Min(value = 0, message = "{account.balance.min}")
    private Double balance;

    @NotNull(message = "{account.type.required}")
    private AccountType accountType;

    private AccountStatus status;


    private String customerId; // Linked Customer's customerId
}
