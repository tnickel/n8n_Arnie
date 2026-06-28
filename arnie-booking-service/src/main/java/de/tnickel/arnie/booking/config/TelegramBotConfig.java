package de.tnickel.arnie.booking.config;

import de.tnickel.arnie.booking.service.TelegramBotService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;

@Configuration
public class TelegramBotConfig {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotConfig.class);

    @Bean
    public TelegramBotsApi telegramBotsApi(Optional<TelegramBotService> telegramBotServiceOpt) throws TelegramApiException {
        log.info("Initializing TelegramBotsApi manually for Spring Boot 3 compatibility...");
        TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
        if (telegramBotServiceOpt.isPresent()) {
            TelegramBotService botService = telegramBotServiceOpt.get();
            log.info("Registering Telegram bot: {}", botService.getBotUsername());
            botsApi.registerBot(botService);
            log.info("Telegram bot successfully registered.");
        } else {
            log.warn("TelegramBotService bean is not present. Skipping bot registration.");
        }
        return botsApi;
    }
}
