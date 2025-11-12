package com.eaglebank;

import com.eaglebank.api.dto.CommonDtos.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiSmokeTest {

    @Autowired
    TestRestTemplate rest;

    @Test
    void endToEnd_basicFlow() {
        // Create user
        CreateUserRequest cu = new CreateUserRequest();
        cu.name = "Test User";
        cu.email = "user@example.com";
        cu.phoneNumber = "+441234567890";
        cu.password = "Password1!";
        cu.address = new AddressDto();
        cu.address.line1 = "1 Road";
        cu.address.town = "Town";
        cu.address.county = "County";
        cu.address.postcode = "AB1 2CD";

        ResponseEntity<UserResponse> created = rest.postForEntity("/v1/users", cu, UserResponse.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String userId = created.getBody().id;

        // Login
        LoginRequest lr = new LoginRequest();
        lr.email = cu.email;
        lr.password = cu.password;
        ResponseEntity<TokenResponse> tokenRes = rest.postForEntity("/v1/auth/login", lr, TokenResponse.class);
        assertThat(tokenRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        String token = tokenRes.getBody().token;

        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(token);

        // Create account
        CreateBankAccountRequest car = new CreateBankAccountRequest();
        car.name = "My Account";
        car.accountType = "personal";
        ResponseEntity<BankAccountResponse> acc = rest.exchange("/v1/accounts", HttpMethod.POST, new HttpEntity<>(car, h), BankAccountResponse.class);
        assertThat(acc.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String accountNumber = acc.getBody().accountNumber;

        // Deposit
        CreateTransactionRequest tr = new CreateTransactionRequest();
        tr.amount = new java.math.BigDecimal("100.00");
        tr.currency = "GBP";
        tr.type = "deposit";
        tr.reference = "Initial";
        ResponseEntity<TransactionResponse> txn = rest.exchange("/v1/accounts/"+accountNumber+"/transactions",
                HttpMethod.POST, new HttpEntity<>(tr, h), TransactionResponse.class);
        assertThat(txn.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Fetch account - balance updated
        ResponseEntity<BankAccountResponse> accFetched = rest.exchange("/v1/accounts/"+accountNumber, HttpMethod.GET, new HttpEntity<>(h), BankAccountResponse.class);
        assertThat(accFetched.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(accFetched.getBody().balance.toPlainString()).isEqualTo("100.00");
    }
}
