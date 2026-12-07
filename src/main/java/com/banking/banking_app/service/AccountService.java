package com.banking.banking_app.service;

import com.banking.banking_app.dto.AccountResponse;
import com.banking.banking_app.dto.CreateAccountRequest;
import com.banking.banking_app.entity.Account;
import com.banking.banking_app.entity.AccountStatus;
import com.banking.banking_app.entity.AccountType;
import com.banking.banking_app.exception.AccountNotFoundException;
import com.banking.banking_app.exception.DuplicateAccountException;
import com.banking.banking_app.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

/**
 * Business service for creating and querying bank accounts.
 */
@Service
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * Creates and persists a new bank account in core-db.
     */
    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        String accountNumber = resolveAccountNumber(request.accountNumber());

        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountHolderName(request.accountHolderName().trim());
        account.setEmail(trimToNull(request.email()));
        account.setPhoneNumber(trimToNull(request.phoneNumber()));
        account.setBalance(request.balance() != null ? request.balance() : BigDecimal.ZERO);
        account.setCurrency(resolveCurrency(request.currency()));
        account.setAccountType(request.accountType() != null ? request.accountType() : AccountType.CHECKING);
        account.setStatus(AccountStatus.ACTIVE);

        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    /**
     * Returns all bank accounts.
     */
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    /**
     * Finds a bank account by its primary key ID.
     */
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));
        return AccountResponse.from(account);
    }

    /**
     * Finds a bank account by its unique account number.
     */
    @Transactional(readOnly = true)
    public AccountResponse getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber.trim())
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
        return AccountResponse.from(account);
    }

    private String resolveAccountNumber(String requestedNumber) {
        String trimmed = trimToNull(requestedNumber);
        if (trimmed != null) {
            if (accountRepository.existsByAccountNumber(trimmed)) {
                throw new DuplicateAccountException("Account number already exists: " + trimmed);
            }
            return trimmed;
        }
        String generated;
        do {
            generated = generateAccountNumber();
        } while (accountRepository.existsByAccountNumber(generated));
        return generated;
    }

    private String generateAccountNumber() {
        long suffix = Math.abs(RANDOM.nextLong()) % 10_000_000_000L;
        return String.format("10%010d", suffix);
    }

    private String resolveCurrency(String currency) {
        String trimmed = trimToNull(currency);
        return trimmed != null ? trimmed.toUpperCase(Locale.ROOT) : "VND";
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
