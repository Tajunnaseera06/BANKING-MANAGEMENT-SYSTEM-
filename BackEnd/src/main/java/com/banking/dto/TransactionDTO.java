package com.banking.dto;

import com.banking.enums.TransactionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDTO {

    private Long id;

    private String transactionId;

    @NotNull(message = "{transaction.amount.required}")
    @Min(value = 1, message = "{transaction.amount.min}")
    private Double amount;

    @NotNull(message = "{transaction.type.required}")
    private TransactionType transactionType;

    private LocalDateTime timestamp;

    @NotBlank(message = "{transaction.description.required}")
    private String description;

    @NotBlank(message = "Source account number is required")
    private String sourceAccountNumber;

    private String destinationAccountNumber; // Optional for deposits/withdrawals
}
