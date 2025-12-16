package uz.pdp.rent_car_2.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import uz.pdp.rent_car_2.dto.BookingDto;

import java.io.File;
import java.net.URL;

@Component
public class MessageSender {

    private static final Logger logger = LoggerFactory.getLogger(MessageSender.class);
    private final TelegramClient telegramClient;

    public MessageSender(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    /** ===================== Matn yuborish ===================== */
    public void sendMessage(Long chatId, String text) throws TelegramApiException {
        sendMessage(chatId, text, (ReplyKeyboardMarkup) null);
    }

    public void sendMessage(Long chatId, String text, ReplyKeyboardMarkup keyboard) throws TelegramApiException {
        SendMessage msg = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
        if (keyboard != null) msg.setReplyMarkup(keyboard);
        telegramClient.execute(msg);
    }

    public void sendMessage(Long chatId, String text, InlineKeyboardMarkup inlineKeyboard) throws TelegramApiException {
        SendMessage msg = SendMessage.builder()
                .chatId(chatId.toString())
                .text(text)
                .build();
        if (inlineKeyboard != null) msg.setReplyMarkup(inlineKeyboard);
        telegramClient.execute(msg);
    }

    /** ===================== Rasm yuborish ===================== */
    public void sendPhoto(Long chatId, String filePath, String caption, InlineKeyboardMarkup markup) throws TelegramApiException {
        if (filePath == null || filePath.isBlank()) {
            // Agar rasm yo‘q bo‘lsa, faqat matn yuboriladi
            sendMessage(chatId, caption, markup);
            return;
        }

        try {
            InputFile inputFile;
            File file = new File(filePath);

            if (file.exists()) {
                inputFile = new InputFile(file);
            } else if (filePath.startsWith("http")) {
                inputFile = new InputFile(filePath);
            } else {
                URL resource = getClass().getClassLoader().getResource(filePath);
                if (resource == null) throw new Exception("Rasm topilmadi: " + filePath);
                inputFile = new InputFile(new File(resource.getFile()));
            }

            SendPhoto photo = SendPhoto.builder()
                    .chatId(chatId.toString())
                    .photo(inputFile)
                    .caption(caption)
                    .replyMarkup(markup)
                    .build();

            telegramClient.execute(photo);

        } catch (Exception e) {
            logger.warn("Rasm yuborishda xato: {}. Faqat matn yuboriladi.", filePath, e);
            sendMessage(chatId, caption, markup);
        }
    }

    /** ===================== Booking uchun tezkor matn ===================== */
    public void sendBookingConfirmation(Long chatId, BookingDto booking) throws TelegramApiException {
        String text = "✅ Bron muvaffaqiyatli yaratildi!\n" +
                "🚗 Mashina: " + booking.getCarName() + "\n" +
                "📅 Sana: " + booking.getPickupDate() + " → " + booking.getReturnDate() + "\n" +
                "💰 Narxi: " + booking.getTotalPrice();
        sendMessage(chatId, text);
    }

}
