package com.banking.banking_app.exception;

/**
 * Thrown when attempting to create an account with an already existing account number.
 */
public class DuplicateAccountException extends RuntimeException {

    public DuplicateAccountException(String message) {
        super(message);
    }
}
