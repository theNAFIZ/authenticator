package com.naimur.authenticator.service;

import com.naimur.authenticator.model.TotpAccount;
import com.naimur.authenticator.model.UserState;
import com.naimur.authenticator.repository.TotpAccountRepository;
import com.naimur.authenticator.repository.UserStateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TotpService {

    private final TotpAccountRepository accountRepository;
    private final UserStateRepository userStateRepository;
    private final EncryptionService encryptionService;

    public TotpService(TotpAccountRepository accountRepository, UserStateRepository userStateRepository, EncryptionService encryptionService) {
        this.accountRepository = accountRepository;
        this.userStateRepository = userStateRepository;
        this.encryptionService = encryptionService;
    }

    public String handleGetCode(Long chatId, String accountName) {
        Optional<TotpAccount> account = accountRepository
                .findByChatIdAndAccountNameAndActive(chatId, accountName.toLowerCase(), true);

        if (account.isPresent()) {
            String secret = encryptionService.decrypt(account.get().getEncryptedSecret());
            String totp = TotpGenerator.generate(secret);
            int remaining = TotpGenerator.getRemainingSeconds();

            return String.format("🔑 *%s*\n\n`%s`\n\n⏱ Valid for %d seconds",
                    accountName, totp, remaining);
        } else {
            return "❌ Account '" + accountName + "' not found.\n\nUse /list to see your accounts.";
        }
    }

    public String handleListAccounts(Long chatId) {
        List<TotpAccount> accounts = accountRepository.findAllByChatIdAndActive(chatId, true);

        if (accounts.isEmpty()) {
            return "📭 No accounts registered yet.\n\nUse /add to register your first account.";
        } else {
            StringBuilder sb = new StringBuilder("📋 *Your Accounts:*\n\n");
            for (TotpAccount acc : accounts) {
                sb.append("• ").append(acc.getAccountName()).append("\n");
            }
            sb.append("\n💡 Use: `/get accountname`");
            return sb.toString();
        }
    }

    public String registerAccount(Long chatId, String accountName, String totpSecret) {
        Optional<TotpAccount> existing = accountRepository
                .findByChatIdAndAccountNameAndActive(chatId, accountName.toLowerCase(), true);

        if (existing.isPresent()) {
            return "⚠️ Account '" + accountName + "' already exists!";
        }

        try {
            TotpGenerator.generate(totpSecret);

            String encrypted = encryptionService.encrypt(totpSecret);
            TotpAccount account = new TotpAccount(chatId, accountName.toLowerCase(), encrypted);
            accountRepository.save(account);

            return "✅ Account '" + accountName + "' registered successfully!\n\nUse `/get " + accountName + "` to get codes.";
        } catch (Exception e) {
            return "❌ Invalid TOTP secret. Please check and try again.";
        }
    }

    public String deleteAccount(Long chatId, String accountName) {
        Optional<TotpAccount> account = accountRepository
                .findByChatIdAndAccountNameAndActive(chatId, accountName.toLowerCase(), true);

        if (account.isPresent()) {
            account.get().setActive(false);
            accountRepository.save(account.get());
            return "✅ Account '" + accountName + "' deleted successfully.";
        } else {
            return "❌ Account '" + accountName + "' not found.";
        }
    }

    public void setUserState(Long chatId, String state, String tempData) {
        UserState userState = userStateRepository.findById(chatId)
                .orElse(new UserState(chatId, null, null));
        userState.setState(state);
        userState.setTempData(tempData);
        userStateRepository.save(userState);
    }

    public Optional<UserState> getUserState(Long chatId) {
        return userStateRepository.findById(chatId);
    }

    public void clearUserState(Long chatId) {
        userStateRepository.deleteById(chatId);
    }
}
