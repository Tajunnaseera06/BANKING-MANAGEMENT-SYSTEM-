package com.banking.util;

import com.banking.dto.TransactionDTO;
import com.banking.entity.Transaction;

public class TransactionMapper {

    public static TransactionDTO toDTO(Transaction transaction) {
        if (transaction == null) {
            return null;
        }
        return TransactionDTO.builder()
                .id(transaction.getId())
                .transactionId(transaction.getTransactionId())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .timestamp(transaction.getTimestamp())
                .description(transaction.getDescription())
                .sourceAccountNumber(transaction.getSourceAccount() != null ? transaction.getSourceAccount().getAccountNumber() : null)
                .destinationAccountNumber(transaction.getDestinationAccount() != null ? transaction.getDestinationAccount().getAccountNumber() : null)
                .build();
    }

    public static Transaction toEntity(TransactionDTO dto) {
        if (dto == null) {
            return null;
        }
        return Transaction.builder()
                .id(dto.getId())
                .transactionId(dto.getTransactionId())
                .amount(dto.getAmount())
                .transactionType(dto.getTransactionType())
                .timestamp(dto.getTimestamp())
                .description(dto.getDescription())
                .build();
    }
}
