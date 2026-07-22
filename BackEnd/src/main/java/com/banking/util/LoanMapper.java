package com.banking.util;

import com.banking.dto.LoanDTO;
import com.banking.entity.Loan;

public class LoanMapper {

    public static LoanDTO toDTO(Loan loan) {
        if (loan == null) {
            return null;
        }
        return LoanDTO.builder()
                .id(loan.getId())
                .loanId(loan.getLoanId())
                .amount(loan.getAmount())
                .interestRate(loan.getInterestRate())
                .durationMonths(loan.getDurationMonths())
                .loanType(loan.getLoanType())
                .status(loan.getStatus())
                .appliedDate(loan.getAppliedDate())
                .customerId(loan.getCustomer() != null ? loan.getCustomer().getCustomerId() : null)
                .approvedByAdminName(loan.getApprovedByAdmin() != null ? loan.getApprovedByAdmin().getName() : null)
                .build();
    }

    public static Loan toEntity(LoanDTO dto) {
        if (dto == null) {
            return null;
        }
        return Loan.builder()
                .id(dto.getId())
                .loanId(dto.getLoanId())
                .amount(dto.getAmount())
                .interestRate(dto.getInterestRate())
                .durationMonths(dto.getDurationMonths())
                .loanType(dto.getLoanType())
                .status(dto.getStatus())
                .appliedDate(dto.getAppliedDate())
                .build();
    }
}
