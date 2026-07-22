package com.banking.controller;

import com.banking.dto.AccountDTO;
import com.banking.dto.CustomerDTO;
import com.banking.dto.LoanDTO;
import com.banking.dto.TransactionDTO;
import com.banking.service.BankService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bank")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Bank Management Operations", description = "Endpoints for customer management, account opening, and transaction auditing")
public class BankController {

    private final BankService bankService;

    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    @PostMapping("/customers")
    @Operation(summary = "Onboard a new customer")
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO created = bankService.createCustomer(customerDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/customers/{id}")
    @Operation(summary = "Update customer details")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO updated = bankService.updateCustomer(id, customerDTO);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/accounts")
    @Operation(summary = "Open an account for a customer")
    public ResponseEntity<AccountDTO> openAccount(@Valid @RequestBody AccountDTO accountDTO) {
        AccountDTO opened = bankService.openAccount(accountDTO);
        return new ResponseEntity<>(opened, HttpStatus.CREATED);
    }

    @GetMapping("/customers/{customerId}")
    @Operation(summary = "View details of a customer by customer ID")
    public ResponseEntity<CustomerDTO> getCustomerDetails(@PathVariable String customerId) {
        CustomerDTO details = bankService.getCustomerDetails(customerId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/loans/pending")
    @Operation(summary = "View list of pending loan requests")
    public ResponseEntity<List<LoanDTO>> getPendingLoans() {
        List<LoanDTO> pending = bankService.getPendingLoans();
        return ResponseEntity.ok(pending);
    }

    @GetMapping("/transactions")
    @Operation(summary = "Audit recent transaction history across the bank")
    public ResponseEntity<List<TransactionDTO>> viewTransactions() {
        List<TransactionDTO> txns = bankService.viewAllTransactions();
        return ResponseEntity.ok(txns);
    }
}
