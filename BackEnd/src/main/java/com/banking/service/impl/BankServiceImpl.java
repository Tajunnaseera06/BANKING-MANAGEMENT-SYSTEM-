package com.banking.service.impl;

import com.banking.dto.AccountDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.LoanDTO;
import com.banking.dto.TransactionDTO;
import com.banking.entity.*;
import com.banking.enums.AccountStatus;
import com.banking.enums.LoanStatus;
import com.banking.enums.UserRole;
import com.banking.exception.CustomerNotFoundException;
import com.banking.repository.*;
import com.banking.service.BankService;
import com.banking.util.AccountMapper;
import com.banking.util.CustomerMapper;
import com.banking.util.LoanMapper;
import com.banking.util.TransactionMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BankServiceImpl implements BankService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    public BankServiceImpl(CustomerRepository customerRepository,
                           AccountRepository accountRepository,
                           UserRepository userRepository,
                           LoanRepository loanRepository,
                           TransactionRepository transactionRepository,
                           PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        if (userRepository.existsByUsername(customerDTO.getUser().getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(customerDTO.getUser().getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .username(customerDTO.getUser().getUsername())
                .password(passwordEncoder.encode(customerDTO.getUser().getPassword()))
                .email(customerDTO.getUser().getEmail())
                .role(UserRole.CUSTOMER)
                .build();

        String uniqueCustId = "CUST" + String.format("%06d", (int) (Math.random() * 1000000));
        while (customerRepository.existsByCustomerId(uniqueCustId)) {
            uniqueCustId = "CUST" + String.format("%06d", (int) (Math.random() * 1000000));
        }

        Customer customer = Customer.builder()
                .customerId(uniqueCustId)
                .firstName(customerDTO.getFirstName())
                .lastName(customerDTO.getLastName())
                .phone(customerDTO.getPhone())
                .address(customerDTO.getAddress())
                .user(user)
                .build();

        Customer saved = customerRepository.save(customer);
        return CustomerMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));

        customer.setFirstName(customerDTO.getFirstName());
        customer.setLastName(customerDTO.getLastName());
        customer.setPhone(customerDTO.getPhone());
        customer.setAddress(customerDTO.getAddress());

        User user = customer.getUser();
        if (customerDTO.getUser() != null && customerDTO.getUser().getEmail() != null) {
            user.setEmail(customerDTO.getUser().getEmail());
        }
        userRepository.save(user);

        Customer saved = customerRepository.save(customer);
        return CustomerMapper.toDTO(saved);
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
    public CustomerDTO getCustomerDetails(String customerId) {
        Customer customer = customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + customerId));
        return CustomerMapper.toDTO(customer);
    }

    @Override
    public List<LoanDTO> getPendingLoans() {
        return loanRepository.findAll().stream()
                .filter(loan -> loan.getStatus() == LoanStatus.PENDING)
                .map(LoanMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionDTO> viewAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }
}
