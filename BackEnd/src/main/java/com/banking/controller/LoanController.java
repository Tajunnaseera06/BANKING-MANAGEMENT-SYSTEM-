package com.banking.controller;

import com.banking.dto.LoanDTO;
import com.banking.enums.LoanStatus;
import com.banking.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loan Management", description = "Endpoints for applying for a loan, checking application status, and calculating EMIs")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Submit a new loan application")
    public ResponseEntity<LoanDTO> applyLoan(@Valid @RequestBody LoanDTO loanDTO) {
        LoanDTO applied = loanService.applyLoan(loanDTO);
        return new ResponseEntity<>(applied, HttpStatus.CREATED);
    }

    @GetMapping("/{loanId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Retrieve status of a loan application")
    public ResponseEntity<LoanStatus> getStatus(@PathVariable String loanId) {
        LoanStatus status = loanService.getLoanStatus(loanId);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get loan application history for a specific customer ID")
    public ResponseEntity<List<LoanDTO>> getCustomerLoans(@PathVariable String customerId) {
        List<LoanDTO> loans = loanService.getLoanHistory(customerId);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/emi-calculator")
    @Operation(summary = "Calculate Equated Monthly Installment (EMI)")
    public ResponseEntity<Double> calculateEMI(@RequestParam Double principal,
                                               @RequestParam Double rate,
                                               @RequestParam Integer durationMonths) {
        Double emi = loanService.calculateEMI(principal, rate, durationMonths);
        return ResponseEntity.ok(emi);
    }
}
