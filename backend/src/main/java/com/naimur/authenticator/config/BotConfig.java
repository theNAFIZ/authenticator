package com.naimur.authenticator.config;

import com.naimur.authenticator.bot.TotpBot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;

@Configuration
public class BotConfig {

    @Value("${telegram.bot.token}")
    private String botToken;

    @Bean
    public TelegramClient telegramClient() {
        return new OkHttpTelegramClient(botToken);
    }

    @Bean
    public TelegramBotsLongPollingApplication telegramBotsApplication(TotpBot totpBot) {
        try {
            TelegramBotsLongPollingApplication botsApplication =
                    new TelegramBotsLongPollingApplication();
            botsApplication.registerBot(botToken, totpBot);
            return botsApplication;
        } catch (Exception e) {
            throw new RuntimeException("Failed to register bot", e);
        }
    }
}
