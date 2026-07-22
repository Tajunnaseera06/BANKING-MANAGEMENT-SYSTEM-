package com.banking.service;

import com.banking.dto.AccountDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.LoanDTO;
import com.banking.dto.TransactionDTO;

import java.util.List;

public interface BankService {
    CustomerDTO createCustomer(CustomerDTO customerDTO);
    CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO);
    AccountDTO openAccount(AccountDTO accountDTO);
    CustomerDTO getCustomerDetails(String customerId);
    List<LoanDTO> getPendingLoans();
    List<TransactionDTO> viewAllTransactions();
}
