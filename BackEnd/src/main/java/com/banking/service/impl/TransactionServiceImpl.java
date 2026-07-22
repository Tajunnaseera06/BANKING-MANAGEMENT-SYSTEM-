package com.banking.service.impl;

import com.banking.dto.TransactionDTO;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.enums.AccountStatus;
import com.banking.enums.TransactionType;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.service.TransactionService;
import com.banking.util.TransactionMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    private void verifyAccountOwnership(Account account) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            boolean isCustomer = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));
            if (isCustomer) {
                String username = authentication.getName();
                if (account.getCustomer() == null || account.getCustomer().getUser() == null || 
                    !account.getCustomer().getUser().getUsername().equals(username)) {
                    throw new AccessDeniedException("Access denied: You do not own this account");
                }
            }
        }
    }

    @Override
    @Transactional
    public TransactionDTO deposit(String accountNumber, Double amount, String description) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccountException("Account not found: " + accountNumber));

        verifyAccountOwnership(account);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountException("Cannot deposit. Account status is " + account.getStatus());
        }

        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .transactionId("TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .amount(amount)
                .transactionType(TransactionType.DEPOSIT)
                .timestamp(LocalDateTime.now())
                .description(description)
                .sourceAccount(account)
                .build();

        Transaction savedTxn = transactionRepository.save(txn);
        return TransactionMapper.toDTO(savedTxn);
    }

    @Override
    @Transactional
    public TransactionDTO withdraw(String accountNumber, Double amount, String description) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccountException("Account not found: " + accountNumber));

        verifyAccountOwnership(account);

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountException("Cannot withdraw. Account status is " + account.getStatus());
        }

        if (account.getBalance() < amount) {
            throw new InsufficientBalanceException("Account number " + accountNumber + " has insufficient balance. Required: " + amount + ", Available: " + account.getBalance());
        }

        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);

        Transaction txn = Transaction.builder()
                .transactionId("TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .amount(amount)
                .transactionType(TransactionType.WITHDRAW)
                .timestamp(LocalDateTime.now())
                .description(description)
                .sourceAccount(account)
                .build();

        Transaction savedTxn = transactionRepository.save(txn);
        return TransactionMapper.toDTO(savedTxn);
    }

    @Override
    @Transactional
    public TransactionDTO transfer(String fromAccountNumber, String toAccountNumber, Double amount, String description) {
        Account fromAccount = accountRepository.findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new InvalidAccountException("Source account not found: " + fromAccountNumber));

        verifyAccountOwnership(fromAccount);

        Account toAccount = accountRepository.findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new InvalidAccountException("Destination account not found: " + toAccountNumber));

        if (fromAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountException("Cannot transfer. Source account status is " + fromAccount.getStatus());
        }

        if (toAccount.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidAccountException("Cannot transfer. Destination account status is " + toAccount.getStatus());
        }

        if (fromAccount.getBalance() < amount) {
            throw new InsufficientBalanceException("Account number " + fromAccountNumber + " has insufficient balance. Required: " + amount + ", Available: " + fromAccount.getBalance());
        }

        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction txn = Transaction.builder()
                .transactionId("TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .amount(amount)
                .transactionType(TransactionType.TRANSFER)
                .timestamp(LocalDateTime.now())
                .description(description)
                .sourceAccount(fromAccount)
                .destinationAccount(toAccount)
                .build();

        Transaction savedTxn = transactionRepository.save(txn);
        return TransactionMapper.toDTO(savedTxn);
    }

    @Override
    public List<TransactionDTO> getMiniStatement(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccountException("Account not found with number: " + accountNumber));

        verifyAccountOwnership(account);

        return transactionRepository.findFirst10BySourceAccountAccountNumberOrDestinationAccountAccountNumberOrderByTimestampDesc(accountNumber, accountNumber)
                .stream()
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionDTO> getTransactionHistory(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccountException("Account not found with number: " + accountNumber));

        verifyAccountOwnership(account);

        return transactionRepository.findBySourceAccountAccountNumberOrDestinationAccountAccountNumberOrderByTimestampDesc(accountNumber, accountNumber)
                .stream()
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionDTO> getTransactionHistoryForCustomer(String username) {
        return transactionRepository.findBySourceAccountCustomerUserUsernameOrDestinationAccountCustomerUserUsernameOrderByTimestampDesc(username, username)
                .stream()
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }
}

