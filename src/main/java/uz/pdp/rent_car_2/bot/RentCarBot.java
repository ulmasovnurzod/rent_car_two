package uz.pdp.rent_car_2.bot;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import uz.pdp.rent_car_2.service.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RentCarBot implements SpringLongPollingBot {
    private static final Logger logger = LoggerFactory.getLogger(RentCarBot.class);

    private final MessageHandler messageHandler;
    private final CallbackQueryHandler callbackQueryHandler;
    private final TelegramClient telegramClient;

    @Getter
    private final String botToken;
    @Getter
    private final String botUsername;

    private final Map<Long, String> userStates = new ConcurrentHashMap<>();
    private final Map<String, Object> tempData = new ConcurrentHashMap<>();

    public RentCarBot(MessageHandler messageHandler,
                      CallbackQueryHandler callbackQueryHandler,
                      @Value("${telegram.bot.token}") String botToken,
                      @Value("${telegram.bot.username}") String botUsername) {

        this.messageHandler = messageHandler;
        this.callbackQueryHandler = callbackQueryHandler;
        this.botToken = botToken;
        this.botUsername = botUsername;

        this.telegramClient = new OkHttpTelegramClient(botToken);
    }

    public TelegramClient getTelegramClient() {
        return telegramClient;
    }

    @PostConstruct
    public void init() {
        logger.info("Bot initialized with username: {}", botUsername);
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return updates -> {
            for (Update update : updates) {
                try {
                    if (update.hasMessage()) {
                        // Matnli xabar yoki contact, sticker va h.k.
                        messageHandler.handleMessage(update.getMessage(), userStates, tempData);
                    } else if (update.hasCallbackQuery()) {
                        // Inline keyboard tugmalari
                        callbackQueryHandler.handleCallbackQuery(update.getCallbackQuery(), userStates, tempData);
                    }
                } catch (Exception e) {
                    // Error logging
                    logger.error("Update processing error: {}", update, e);
                }
            }
        };
    }
}