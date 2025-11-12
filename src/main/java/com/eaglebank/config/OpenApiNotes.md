OpenAPI deviations and additions:
- Added `/v1/auth/login` for JWT issuance (as requested in the test). This endpoint is not in the provided spec and should be added there.
- Money is stored as BigDecimal and serialized as number with 2 decimal places; the original spec uses `format: double` which can lose precision.
- `TransactionResponse.id` pattern in the provided spec is `^tan-[A-Za-z0-9]$` (single char). Implementation uses `^tan-[A-Za-z0-9]+$`.
- `BankAccountResponse.accountNumber` constraint was under `format` instead of `pattern` in spec. Implementation enforces server-side pattern `^01\d{6}$`.
