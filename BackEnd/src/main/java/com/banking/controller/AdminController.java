package com.banking.controller;

import com.banking.dto.*;
import com.banking.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin Operations", description = "Endpoints for bank administrators to manage customers, accounts, loans, and system reports")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Customer management
    @PostMapping("/customers")
    @Operation(summary = "Onboard a new customer")
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO created = adminService.createCustomer(customerDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/customers/{id}")
    @Operation(summary = "Update customer details")
    public ResponseEntity<CustomerDTO> updateCustomer(@PathVariable Long id, @Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO updated = adminService.updateCustomer(id, customerDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/customers/{id}")
    @Operation(summary = "Delete a customer")
    public ResponseEntity<String> deleteCustomer(@PathVariable Long id) {
        adminService.deleteCustomer(id);
        return ResponseEntity.ok("Customer deleted successfully");
    }

    @GetMapping("/customers")
    @Operation(summary = "Get list of all customers")
    public ResponseEntity<List<CustomerDTO>> getAllCustomers() {
        return ResponseEntity.ok(adminService.getAllCustomers());
    }

    // Account management
    @PostMapping("/accounts")
    @Operation(summary = "Open a savings or current account for a customer")
    public ResponseEntity<AccountDTO> createAccount(@Valid @RequestBody AccountDTO accountDTO) {
        AccountDTO created = adminService.createAccount(accountDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/accounts/{accountNumber}/close")
    @Operation(summary = "Close an account")
    public ResponseEntity<AccountDTO> closeAccount(@PathVariable String accountNumber) {
        AccountDTO closed = adminService.closeAccount(accountNumber);
        return ResponseEntity.ok(closed);
    }

    @GetMapping("/accounts")
    @Operation(summary = "Get list of all accounts")
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        return ResponseEntity.ok(adminService.getAllAccounts());
    }

    // Loan processing
    @PutMapping("/loans/{loanId}/approve")
    @Operation(summary = "Approve a pending loan application")
    public ResponseEntity<LoanDTO> approveLoan(@PathVariable String loanId, Principal principal) {
        LoanDTO approved = adminService.approveLoan(loanId, principal.getName());
        return ResponseEntity.ok(approved);
    }

    @PutMapping("/loans/{loanId}/reject")
    @Operation(summary = "Reject a pending loan application")
    public ResponseEntity<LoanDTO> rejectLoan(@PathVariable String loanId, Principal principal) {
        LoanDTO rejected = adminService.rejectLoan(loanId, principal.getName());
        return ResponseEntity.ok(rejected);
    }

    // Dashboard and reports
    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard KPI statistics")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/reports")
    @Operation(summary = "Get global reports of all bank transactions")
    public ResponseEntity<List<TransactionDTO>> getReports() {
        return ResponseEntity.ok(adminService.getReports());
    }
}
