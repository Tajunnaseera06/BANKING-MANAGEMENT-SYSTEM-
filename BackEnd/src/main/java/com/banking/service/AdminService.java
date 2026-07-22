package com.banking.service;

import com.banking.dto.AccountDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.LoanDTO;
import com.banking.dto.TransactionDTO;

import java.util.List;
import java.util.Map;

public interface AdminService {
    CustomerDTO createCustomer(CustomerDTO customerDTO);
    CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO);
    void deleteCustomer(Long id);
    List<CustomerDTO> getAllCustomers();

    AccountDTO createAccount(AccountDTO accountDTO);
    AccountDTO closeAccount(String accountNumber);
    List<AccountDTO> getAllAccounts();

    LoanDTO approveLoan(String loanId, String adminUsername);
    LoanDTO rejectLoan(String loanId, String adminUsername);

    Map<String, Object> getDashboardStats();
    List<TransactionDTO> getReports();
}
