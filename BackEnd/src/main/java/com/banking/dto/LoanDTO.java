package com.banking.dto;

import com.banking.enums.LoanStatus;
import com.banking.enums.LoanType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanDTO {

    private Long id;

    private String loanId;

    @NotNull(message = "{loan.amount.required}")
    @Min(value = 1, message = "{loan.amount.min}")
    private Double amount;

    private Double interestRate;

    @NotNull(message = "{loan.duration.required}")
    @Min(value = 1, message = "{loan.duration.min}")
    private Integer durationMonths;

    @NotNull(message = "{loan.type.required}")
    private LoanType loanType;

    private LoanStatus status;

    private LocalDateTime appliedDate;

    @NotNull(message = "Customer ID is required")
    private String customerId; // Linked Customer's customerId

    private String approvedByAdminName;
}
