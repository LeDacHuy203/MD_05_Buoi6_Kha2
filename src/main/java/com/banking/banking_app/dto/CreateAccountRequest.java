package com.banking.banking_app.dto;

import com.banking.banking_app.entity.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Request payload for creating a new bank account.
 */
public record CreateAccountRequest(
        @Size(max = 30, message = "Account number must not exceed 30 characters")
        String accountNumber,

        @NotBlank(message = "Account holder name is required")
        @Size(max = 100, message = "Account holder name must not exceed 100 characters")
        String accountHolderName,

        @Email(message = "Email must be valid")
        @Size(max = 120, message = "Email must not exceed 120 characters")
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @DecimalMin(value = "0.00", message = "Initial balance must be non-negative")
        BigDecimal balance,

        @Size(max = 10, message = "Currency must not exceed 10 characters")
        String currency,

        AccountType accountType
) {
}
