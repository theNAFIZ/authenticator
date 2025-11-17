package com.naimur.authenticator.dto;

public class TotpCodeResponse {
    private String accountName;
    private String code;
    private int validFor;

    public TotpCodeResponse(String accountName, String code, int validFor) {
        this.accountName = accountName;
        this.code = code;
        this.validFor = validFor;
    }

    public String getAccountName() { return accountName; }
    public String getCode() { return code; }
    public int getValidFor() { return validFor; }
}
