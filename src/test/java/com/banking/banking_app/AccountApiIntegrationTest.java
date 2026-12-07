package com.banking.banking_app;

import com.banking.banking_app.dto.AccountResponse;
import com.banking.banking_app.dto.CreateAccountRequest;
import com.banking.banking_app.entity.AccountStatus;
import com.banking.banking_app.entity.AccountType;
import com.banking.banking_app.exception.AccountNotFoundException;
import com.banking.banking_app.exception.DuplicateAccountException;
import com.banking.banking_app.repository.AccountRepository;
import com.banking.banking_app.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AccountApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountService accountService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void createAndQueryAccountViaRestEndpoints() throws Exception {
        String payload = """
                {
                  "accountHolderName": "Nguyen Van A",
                  "email": "vana@example.com",
                  "phoneNumber": "0901234567",
                  "balance": 5000000.00,
                  "currency": "vnd",
                  "accountType": "SAVINGS"
                }
                """;

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.accountNumber").isNotEmpty())
                .andExpect(jsonPath("$.accountHolderName").value("Nguyen Van A"))
                .andExpect(jsonPath("$.balance").value(5000000.00))
                .andExpect(jsonPath("$.currency").value("VND"))
                .andExpect(jsonPath("$.accountType").value("SAVINGS"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        var saved = accountRepository.findAll().get(0);

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].accountNumber").value(saved.getAccountNumber()));

        mockMvc.perform(get("/api/accounts/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountHolderName").value("Nguyen Van A"));

        mockMvc.perform(get("/api/accounts/number/{accountNumber}", saved.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()));
    }

    @Test
    void createAccountValidationFailureReturns400() throws Exception {
        String payload = """
                {
                  "accountHolderName": "",
                  "balance": -100
                }
                """;

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details.accountHolderName").exists())
                .andExpect(jsonPath("$.details.balance").exists());
    }

    @Test
    void duplicateAccountNumberReturns409AndMissingAccountReturns404() throws Exception {
        CreateAccountRequest request = new CreateAccountRequest(
                "100000000001",
                "Tran Thi B",
                null,
                null,
                new BigDecimal("1000.00"),
                null,
                AccountType.CHECKING
        );
        AccountResponse created = accountService.createAccount(request);
        assertThat(created.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(created.currency()).isEqualTo("VND");

        assertThatThrownBy(() -> accountService.createAccount(request))
                .isInstanceOf(DuplicateAccountException.class);

        assertThatThrownBy(() -> accountService.getAccountById(99999L))
                .isInstanceOf(AccountNotFoundException.class);

        mockMvc.perform(get("/api/accounts/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
