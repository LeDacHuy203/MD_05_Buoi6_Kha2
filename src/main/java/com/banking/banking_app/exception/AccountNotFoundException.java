package com.banking.banking_app.exception;

/**
 * Thrown when a requested bank account cannot be found.
 */
public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
