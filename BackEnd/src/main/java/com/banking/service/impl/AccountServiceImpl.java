package com.banking.service.impl;

import com.banking.dto.AccountDTO;
import com.banking.entity.Account;
import com.banking.entity.Customer;
import com.banking.enums.AccountStatus;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.InvalidAccountException;
import com.banking.repository.AccountRepository;
import com.banking.repository.CustomerRepository;
import com.banking.service.AccountService;
import com.banking.util.AccountMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountServiceImpl(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public AccountDTO openAccount(AccountDTO accountDTO) {
        Customer customer = customerRepository.findByCustomerId(accountDTO.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + accountDTO.getCustomerId()));

        String uniqueAccNo = String.format("%012d", (long) (Math.random() * 1000000000000L));
        while (accountRepository.existsByAccountNumber(uniqueAccNo)) {
            uniqueAccNo = String.format("%012d", (long) (Math.random() * 1000000000000L));
        }

        Account account = Account.builder()
                .accountNumber(uniqueAccNo)
                .balance(accountDTO.getBalance())
                .accountType(accountDTO.getAccountType())
                .status(AccountStatus.ACTIVE)
                .customer(customer)
                .build();

        Account saved = accountRepository.save(account);
        return AccountMapper.toDTO(saved);
    }

    @Override
    public AccountDTO getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccountException("Account not found with number: " + accountNumber));
        return AccountMapper.toDTO(account);
    }

    @Override
    public List<AccountDTO> getAccountsByCustomer(String customerId) {
        if (!customerRepository.existsByCustomerId(customerId)) {
            throw new CustomerNotFoundException("Customer not found with ID: " + customerId);
        }
        return accountRepository.findByCustomerCustomerId(customerId).stream()
                .map(AccountMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountDTO> getAccountsByCustomerUsername(String username) {
        return accountRepository.findByCustomerUserUsername(username).stream()
                .map(AccountMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountDTO changeAccountStatus(String accountNumber, AccountStatus status) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccountException("Account not found with number: " + accountNumber));
        account.setStatus(status);
        Account saved = accountRepository.save(account);
        return AccountMapper.toDTO(saved);
    }
}
