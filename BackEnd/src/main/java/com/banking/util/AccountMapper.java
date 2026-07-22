package com.banking.util;

import com.banking.dto.AccountDTO;
import com.banking.entity.Account;

public class AccountMapper {

    public static AccountDTO toDTO(Account account) {
        if (account == null) {
            return null;
        }
        return AccountDTO.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .status(account.getStatus())
                .customerId(account.getCustomer() != null ? account.getCustomer().getCustomerId() : null)
                .build();
    }

    public static Account toEntity(AccountDTO dto) {
        if (dto == null) {
            return null;
        }
        return Account.builder()
                .id(dto.getId())
                .accountNumber(dto.getAccountNumber())
                .balance(dto.getBalance())
                .accountType(dto.getAccountType())
                .status(dto.getStatus())
                .build();
    }
}
