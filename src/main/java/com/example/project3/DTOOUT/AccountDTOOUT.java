package com.example.project3.DTOOUT;

import com.example.project3.Model.Account;

import java.math.BigDecimal;

public record AccountDTOOUT(Integer id, String accountNumber, BigDecimal balance, boolean active) {

    public static AccountDTOOUT from(Account account) {
        return new AccountDTOOUT(account.getId(), account.getAccountNumber(), account.getBalance(), account.getIsActive());
    }
}
