package com.banking.service;

import com.banking.dto.AccountDTO;
import com.banking.enums.AccountStatus;
import java.util.List;

public interface AccountService {
    AccountDTO openAccount(AccountDTO accountDTO);
    AccountDTO getAccountByNumber(String accountNumber);
    List<AccountDTO> getAccountsByCustomer(String customerId);
    List<AccountDTO> getAccountsByCustomerUsername(String username);
    AccountDTO changeAccountStatus(String accountNumber, AccountStatus status);
}
