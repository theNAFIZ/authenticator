package com.naimur.authenticator.model;

import jakarta.persistence.*;

@Entity
@Table(name = "totp_accounts")
public class TotpAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long chatId;

    private Long userId;

    @Column(nullable = false)
    private String accountName;

    @Column(nullable = false, length = 500)
    private String encryptedSecret;

    @Column(nullable = false)
    private boolean active = true;

    public TotpAccount() {}

    public TotpAccount(Long chatId, String accountName, String encryptedSecret) {
        this.chatId = chatId;
        this.accountName = accountName;
        this.encryptedSecret = encryptedSecret;
    }

    public static TotpAccount forWebUser(Long userId, String accountName, String encryptedSecret) {
        TotpAccount account = new TotpAccount();
        account.setUserId(userId);
        account.setAccountName(accountName);
        account.setEncryptedSecret(encryptedSecret);
        return account;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getChatId() { return chatId; }
    public void setChatId(Long chatId) { this.chatId = chatId; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public String getEncryptedSecret() { return encryptedSecret; }
    public void setEncryptedSecret(String encryptedSecret) { this.encryptedSecret = encryptedSecret; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

}
