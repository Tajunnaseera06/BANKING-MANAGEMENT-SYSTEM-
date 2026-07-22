package com.banking.service;

import com.banking.dto.TransactionDTO;
import java.util.List;

public interface TransactionService {
    TransactionDTO deposit(String accountNumber, Double amount, String description);
    TransactionDTO withdraw(String accountNumber, Double amount, String description);
    TransactionDTO transfer(String fromAccountNumber, String toAccountNumber, Double amount, String description);
    List<TransactionDTO> getMiniStatement(String accountNumber);
    List<TransactionDTO> getTransactionHistory(String accountNumber);
    List<TransactionDTO> getTransactionHistoryForCustomer(String username);
}
