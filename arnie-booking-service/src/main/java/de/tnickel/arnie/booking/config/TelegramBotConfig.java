package de.tnickel.arnie.booking.config;

import de.tnickel.arnie.booking.service.TelegramBotService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.BotSession;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PreDestroy;
import java.util.Optional;

@Configuration
public class TelegramBotConfig {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotConfig.class);
    private BotSession botSession;

    @Bean
    public TelegramBotsApi telegramBotsApi(Optional<TelegramBotService> telegramBotServiceOpt) throws TelegramApiException {
        log.info("Initializing TelegramBotsApi manually for Spring Boot 3 compatibility...");
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        if (telegramBotServiceOpt.isPresent()) {
            TelegramBotService botService = telegramBotServiceOpt.get();
            log.info("Registering Telegram bot: {}", botService.getBotUsername());
            this.botSession = botsApi.registerBot(botService);
            log.info("Telegram bot successfully registered.");
        } else {
            log.warn("TelegramBotService bean is not present. Skipping bot registration.");
        }
        return botsApi;
    }

    @PreDestroy
    public void cleanup() {
        if (botSession != null && botSession.isRunning()) {
            log.info("Stopping Telegram Bot Session for clean shutdown...");
            botSession.stop();
            log.info("Telegram Bot Session stopped.");
        }
    }
}
