package com.naimur.authenticator.dto;

public class AccountResponse {
    private Long id;
    private String accountName;

    public AccountResponse(Long id, String accountName) {
        this.id = id;
        this.accountName = accountName;
    }

    public Long getId() { return id; }
    public String getAccountName() { return accountName; }
}
