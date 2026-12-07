package com.banking.banking_app.dto;

import com.banking.banking_app.entity.Account;
import com.banking.banking_app.entity.AccountStatus;
import com.banking.banking_app.entity.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response DTO representing a bank account.
 */
public record AccountResponse(
        Long id,
        String accountNumber,
        String accountHolderName,
        String email,
        String phoneNumber,
        BigDecimal balance,
        String currency,
        AccountType accountType,
        AccountStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /**
     * Maps an {@link Account} entity to an {@link AccountResponse}.
     */
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountHolderName(),
                account.getEmail(),
                account.getPhoneNumber(),
                account.getBalance(),
                account.getCurrency(),
                account.getAccountType(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
