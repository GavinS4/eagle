package com.eaglebank.api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class CommonDtos {

    // User DTOs
    public static class AddressDto {
        @NotBlank public String line1;
        public String line2;
        public String line3;
        @NotBlank public String town;
        @NotBlank public String county;
        @NotBlank public String postcode;
    }

    public static class CreateUserRequest {
        @NotBlank public String name;
        @NotNull public AddressDto address;
        @NotBlank @Pattern(regexp="^\+[1-9]\d{1,14}$") public String phoneNumber;
        @NotBlank @Email public String email;
        @NotBlank public String password;
    }

    public static class UpdateUserRequest {
        public String name;
        public AddressDto address;
        @Pattern(regexp="^\+[1-9]\d{1,14}$") public String phoneNumber;
        @Email public String email;
        public String password;
    }

    public static class UserResponse {
        public String id;
        public String name;
        public AddressDto address;
        public String phoneNumber;
        public String email;
        public OffsetDateTime createdTimestamp;
        public OffsetDateTime updatedTimestamp;
    }

    // Auth
    public static class LoginRequest {
        @NotBlank @Email public String email;
        @NotBlank public String password;
    }
    public static class TokenResponse {
        public String token;
        public TokenResponse(String t){this.token=t;}
    }

    // Account DTOs
    public static class CreateBankAccountRequest {
        @NotBlank public String name;
        @NotBlank @Pattern(regexp="personal") public String accountType;
    }
    public static class UpdateBankAccountRequest {
        public String name;
        @Pattern(regexp="personal") public String accountType;
    }
    public static class BankAccountResponse {
        public String accountNumber;
        public String sortCode;
        public String name;
        public String accountType;
        public BigDecimal balance;
        public String currency;
        public OffsetDateTime createdTimestamp;
        public OffsetDateTime updatedTimestamp;
    }
    public static class ListBankAccountsResponse {
        public List<BankAccountResponse> accounts;
    }

    // Txn DTOs
    public static class CreateTransactionRequest {
        @NotNull @DecimalMin(value="0.00") @Digits(integer=17, fraction=2) public BigDecimal amount;
        @NotBlank @Pattern(regexp="GBP") public String currency;
        @NotBlank @Pattern(regexp="deposit|withdrawal") public String type;
        public String reference;
    }
    public static class TransactionResponse {
        public String id;
        public BigDecimal amount;
        public String currency;
        public String type;
        public String reference;
        public String userId;
        public OffsetDateTime createdTimestamp;
    }
    public static class ListTransactionsResponse {
        public List<TransactionResponse> transactions;
    }

    // Errors
    public static class ErrorResponse {
        public String message;
        public ErrorResponse(String m){this.message=m;}
    }
    public static class BadRequestDetail {
        public String field;
        public String message;
        public String type;
        public BadRequestDetail(String f, String m, String t){field=f;message=m;type=t;}
    }
    public static class BadRequestErrorResponse {
        public String message;
        public List<BadRequestDetail> details;
        public BadRequestErrorResponse(String m, List<BadRequestDetail> d){message=m;details=d;}
    }
}
