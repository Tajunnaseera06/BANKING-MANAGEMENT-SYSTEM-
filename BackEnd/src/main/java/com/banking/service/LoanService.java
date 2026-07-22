package com.banking.service;

import com.banking.dto.LoanDTO;
import com.banking.enums.LoanStatus;
import java.util.List;

public interface LoanService {
    LoanDTO applyLoan(LoanDTO loanDTO);
    LoanStatus getLoanStatus(String loanId);
    List<LoanDTO> getLoanHistory(String customerId);
    List<LoanDTO> getLoanHistoryForCustomerUsername(String username);
    Double calculateEMI(Double principal, Double rate, Integer durationMonths);
}
