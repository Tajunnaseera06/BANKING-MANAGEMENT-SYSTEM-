package com.banking.controller;

import com.banking.dto.AccountDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.LoanDTO;
import com.banking.dto.TransactionDTO;
import com.banking.service.AccountService;
import com.banking.service.CustomerService;
import com.banking.service.LoanService;
import com.banking.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/customer")
@Tag(name = "Customer Operations", description = "Endpoints for logged-in customers to view profile, check accounts, track loans, and review transactions")
public class CustomerController {

    private final CustomerService customerService;
    private final AccountService accountService;
    private final LoanService loanService;
    private final TransactionService transactionService;

    public CustomerController(CustomerService customerService,
                              AccountService accountService,
                              LoanService loanService,
                              TransactionService transactionService) {
        this.customerService = customerService;
        this.accountService = accountService;
        this.loanService = loanService;
        this.transactionService = transactionService;
    }

    @GetMapping("/profile")
    @Operation(summary = "View logged-in customer profile")
    public ResponseEntity<CustomerDTO> getProfile(Principal principal) {
        CustomerDTO profile = customerService.getProfile(principal.getName());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    @Operation(summary = "Update customer profile")
    public ResponseEntity<CustomerDTO> updateProfile(Principal principal, @Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO updated = customerService.updateProfile(principal.getName(), customerDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/profile")
    @Operation(summary = "Delete customer profile")
    public ResponseEntity<String> deleteProfile(Principal principal) {
        customerService.deleteProfile(principal.getName());
        return ResponseEntity.ok("Profile deleted successfully");
    }

    @PostMapping("/profile")
    @Operation(summary = "Add/create customer profile details for the logged-in user")
    public ResponseEntity<CustomerDTO> createProfile(Principal principal, @Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO created = customerService.createProfile(principal.getName(), customerDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/accounts")
    @Operation(summary = "Get all accounts owned by the logged-in customer")
    public ResponseEntity<List<AccountDTO>> getMyAccounts(Principal principal) {
        List<AccountDTO> accounts = accountService.getAccountsByCustomerUsername(principal.getName());
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/loans")
    @Operation(summary = "Get loan applications history for the logged-in customer")
    public ResponseEntity<List<LoanDTO>> getMyLoans(Principal principal) {
        List<LoanDTO> loans = loanService.getLoanHistoryForCustomerUsername(principal.getName());
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get transaction history for all accounts owned by the logged-in customer")
    public ResponseEntity<List<TransactionDTO>> getMyTransactions(Principal principal) {
        List<TransactionDTO> txns = transactionService.getTransactionHistoryForCustomer(principal.getName());
        return ResponseEntity.ok(txns);
    }

    @PostMapping("/loans")
    @Operation(summary = "Submit a new loan application for the logged-in customer")
    public ResponseEntity<LoanDTO> applyLoan(Principal principal, @Valid @RequestBody LoanDTO loanDTO) {
        CustomerDTO customerProfile = customerService.getProfile(principal.getName());
        loanDTO.setCustomerId(customerProfile.getCustomerId());
        LoanDTO applied = loanService.applyLoan(loanDTO);
        return new ResponseEntity<>(applied, HttpStatus.CREATED);
    }
}
