package com.naimur.authenticator.bot;

import com.naimur.authenticator.model.UserState;
import com.naimur.authenticator.service.TotpService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Optional;

@Component
public class TotpBot implements LongPollingSingleThreadUpdateConsumer {

    @Value("${telegram.bot.token}")
    private String botToken;

    private final TelegramClient telegramClient;
    private final TotpService totpService;

    public TotpBot(TelegramClient telegramClient, TotpService totpService) {
        this.telegramClient = telegramClient;
        this.totpService = totpService;
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();

            String response = handleMessage(chatId, messageText);
            sendMessage(chatId, response);
        }
    }

    private String handleMessage(Long chatId, String text) {
        Optional<UserState> userState = totpService.getUserState(chatId);

        if (userState.isPresent()) {
            String state = userState.get().getState();

            if ("AWAITING_ACCOUNT_NAME".equals(state)) {
                totpService.setUserState(chatId, "AWAITING_SECRET", text.trim());
                return """
                        Now send me the TOTP secret key (Base32 encoded).
                        
                        Example: `JBSWY3DPEHPK3PXP`
                        
                        Send /cancel to abort.""";
            } else if ("AWAITING_SECRET".equals(state)) {
                String accountName = userState.get().getTempData();
                String response = totpService.registerAccount(chatId, accountName, text.trim());
                totpService.clearUserState(chatId);
                return response;
            }
        }

        // Handle commands
        if (text.startsWith("/")) {
            return handleCommand(chatId, text);
        } else {
            // Treat plain text as an account name for quick code retrieval
            return totpService.handleGetCode(chatId, text.trim());
        }
    }

    private String handleCommand(Long chatId, String text) {
        String[] parts = text.split(" ", 2);
        String command = parts[0].toLowerCase();

        return switch (command) {
            case "/start" -> """
                    👋 Welcome to TOTP Authenticator Bot!
                    
                    Commands:
                    /add - Add a new account
                    /get <account> - Get TOTP code
                    /list - List all accounts
                    /delete <account> - Delete an account
                    /help - Show this message
                    
                    💡 Quick tip: Just type the account name to get codes instantly!""";
            case "/help" -> """
                    🔐 *TOTP Bot Help*
                    
                    *Commands:*
                    `/add` - Add new account
                    `/get <n>` - Get TOTP code
                    `/list` - Show all accounts
                    `/delete <n>` - Remove account
                    `/cancel` - Cancel current operation
                    
                    *Quick use:*
                    Just type the account name (e.g., `microsoft`) to get the code!""";
            case "/add" -> {
                totpService.setUserState(chatId, "AWAITING_ACCOUNT_NAME", null);
                yield """
                        What name do you want to give this account?
                        
                        Example: `microsoft`, `google`, `github`
                        
                        Send /cancel to abort.""";
            }
            case "/list" -> totpService.handleListAccounts(chatId);
            case "/get" -> {
                if (parts.length < 2) {
                    yield "Usage: `/get accountname`\n\nExample: `/get microsoft`";
                }
                yield totpService.handleGetCode(chatId, parts[1].trim());
            }
            case "/delete" -> {
                if (parts.length < 2) {
                    yield "Usage: `/delete accountname`\n\nExample: `/delete microsoft`";
                }
                yield totpService.deleteAccount(chatId, parts[1].trim());
            }
            case "/cancel" -> {
                totpService.clearUserState(chatId);
                yield "✅ Operation cancelled.";
            }
            default -> "Unknown command. Use /help to see available commands.";
        };
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .parseMode("Markdown")
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException("Failed to send message", e);
        }
    }
}
