package com.banking.controller;

import com.banking.dto.TransactionDTO;
import com.banking.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transaction Controller", description = "Endpoints for initiating deposits, withdrawals, and fund transfers, as well as checking history")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Deposit money into an account")
    public ResponseEntity<TransactionDTO> deposit(@RequestParam String accountNumber,
                                                   @RequestParam Double amount,
                                                   @RequestParam String description) {
        TransactionDTO transaction = transactionService.deposit(accountNumber, amount, description);
        return ResponseEntity.ok(transaction);
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Withdraw money from an account")
    public ResponseEntity<TransactionDTO> withdraw(@RequestParam String accountNumber,
                                                    @RequestParam Double amount,
                                                    @RequestParam String description) {
        TransactionDTO transaction = transactionService.withdraw(accountNumber, amount, description);
        return ResponseEntity.ok(transaction);
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Transfer money between active accounts")
    public ResponseEntity<TransactionDTO> transfer(@RequestParam String fromAccountNumber,
                                                    @RequestParam String toAccountNumber,
                                                    @RequestParam Double amount,
                                                    @RequestParam String description) {
        TransactionDTO transaction = transactionService.transfer(fromAccountNumber, toAccountNumber, amount, description);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/statement/{accountNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Get mini-statement (last 10 transactions) for an account")
    public ResponseEntity<List<TransactionDTO>> getMiniStatement(@PathVariable String accountNumber) {
        List<TransactionDTO> statement = transactionService.getMiniStatement(accountNumber);
        return ResponseEntity.ok(statement);
    }

    @GetMapping("/history/{accountNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @Operation(summary = "Get complete transaction history for an account")
    public ResponseEntity<List<TransactionDTO>> getHistory(@PathVariable String accountNumber) {
        List<TransactionDTO> history = transactionService.getTransactionHistory(accountNumber);
        return ResponseEntity.ok(history);
    }
}
