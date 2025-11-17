package com.naimur.authenticator.dto;

import jakarta.validation.constraints.NotBlank;

public class AddAccountRequest {
    @NotBlank(message = "Account name is required")
    private String accountName;

    @NotBlank(message = "TOTP secret is required")
    private String totpSecret;

    public AddAccountRequest(String accountName, String totpSecret) {
        this.accountName = accountName;
        this.totpSecret = totpSecret;
    }

    public String getAccountName() { return accountName; }
    public String getTotpSecret() { return totpSecret; }
}
