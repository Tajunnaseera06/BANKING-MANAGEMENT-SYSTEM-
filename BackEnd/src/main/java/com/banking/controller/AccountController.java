package com.banking.controller;

import com.banking.dto.AccountDTO;
import com.banking.enums.AccountStatus;
import com.banking.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Account Management", description = "Endpoints for opening, updating status, and retrieving bank account details")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Open a new bank account (Admin/Employee only)")
    public ResponseEntity<AccountDTO> openAccount(@Valid @RequestBody AccountDTO accountDTO) {
        AccountDTO opened = accountService.openAccount(accountDTO);
        return new ResponseEntity<>(opened, HttpStatus.CREATED);
    }

    @GetMapping("/{accountNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get details of a specific account by account number (Admin/Employee only)")
    public ResponseEntity<AccountDTO> getAccount(@PathVariable String accountNumber) {
        AccountDTO account = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all accounts belonging to a specific customer ID (Admin/Employee only)")
    public ResponseEntity<List<AccountDTO>> getCustomerAccounts(@PathVariable String customerId) {
        List<AccountDTO> accounts = accountService.getAccountsByCustomer(customerId);
        return ResponseEntity.ok(accounts);
    }

    @PutMapping("/{accountNumber}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Change the status of an account (Admin only)")
    public ResponseEntity<AccountDTO> changeStatus(@PathVariable String accountNumber, @RequestParam AccountStatus status) {
        AccountDTO updated = accountService.changeAccountStatus(accountNumber, status);
        return ResponseEntity.ok(updated);
    }
}
