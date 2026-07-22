package com.banking.service.impl;

import com.banking.dto.*;
import com.banking.entity.*;
import com.banking.enums.AccountStatus;
import com.banking.enums.LoanStatus;
import com.banking.enums.TransactionType;
import com.banking.enums.UserRole;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.LoanNotFoundException;
import com.banking.repository.*;
import com.banking.service.AdminService;
import com.banking.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(CustomerRepository customerRepository,
                            AccountRepository accountRepository,
                            LoanRepository loanRepository,
                            UserRepository userRepository,
                            AdminRepository adminRepository,
                            TransactionRepository transactionRepository,
                            PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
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
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with ID: " + id));
        customerRepository.delete(customer);
    }

    @Override
    public List<CustomerDTO> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountDTO createAccount(AccountDTO accountDTO) {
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
    @Transactional
    public AccountDTO closeAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new InvalidAccountException("Account not found with number: " + accountNumber));

        account.setStatus(AccountStatus.CLOSED);
        Account saved = accountRepository.save(account);
        return AccountMapper.toDTO(saved);
    }

    @Override
    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public LoanDTO approveLoan(String loanId, String adminUsername) {
        Loan loan = loanRepository.findByLoanId(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new RuntimeException("Loan is already processed. Current status: " + loan.getStatus());
        }

        Admin admin = adminRepository.findByUserUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovedByAdmin(admin);
        Loan saved = loanRepository.save(loan);

        // Credit the loan amount to the customer's first active account if available
        List<Account> accounts = accountRepository.findByCustomerCustomerId(loan.getCustomer().getCustomerId());
        Optional<Account> activeAccountOpt = accounts.stream()
                .filter(acc -> acc.getStatus() == AccountStatus.ACTIVE)
                .findFirst();

        if (activeAccountOpt.isPresent()) {
            Account account = activeAccountOpt.get();
            account.setBalance(account.getBalance() + loan.getAmount());
            accountRepository.save(account);

            // Record transaction
            Transaction transaction = Transaction.builder()
                    .transactionId("TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                    .amount(loan.getAmount())
                    .transactionType(TransactionType.DEPOSIT)
                    .timestamp(LocalDateTime.now())
                    .description("Disbursal of Loan ID: " + loanId)
                    .sourceAccount(account)
                    .build();
            transactionRepository.save(transaction);
        }

        return LoanMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public LoanDTO rejectLoan(String loanId, String adminUsername) {
        Loan loan = loanRepository.findByLoanId(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found with ID: " + loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new RuntimeException("Loan is already processed. Current status: " + loan.getStatus());
        }

        Admin admin = adminRepository.findByUserUsername(adminUsername)
                .orElseThrow(() -> new RuntimeException("Admin user not found"));

        loan.setStatus(LoanStatus.REJECTED);
        loan.setApprovedByAdmin(admin);
        Loan saved = loanRepository.save(loan);
        return LoanMapper.toDTO(saved);
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCustomers", customerRepository.count());

        double totalDeposits = accountRepository.findAll().stream()
                .mapToDouble(Account::getBalance)
                .sum();
        stats.put("totalDeposits", totalDeposits);

        double totalLoansApproved = loanRepository.findAll().stream()
                .filter(l -> l.getStatus() == LoanStatus.APPROVED)
                .mapToDouble(Loan::getAmount)
                .sum();
        stats.put("totalLoansApproved", totalLoansApproved);

        long activeAccounts = accountRepository.findAll().stream()
                .filter(acc -> acc.getStatus() == AccountStatus.ACTIVE)
                .count();
        stats.put("activeAccountsCount", activeAccounts);

        return stats;
    }

    @Override
    public List<TransactionDTO> getReports() {
        return transactionRepository.findAll().stream()
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }
}
