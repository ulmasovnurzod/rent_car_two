package uz.pdp.rent_car_2.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.message. Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import uz.pdp.rent_car_2.dto.BookingDto;
import uz.pdp.rent_car_2.entity.TelegramUser;
import uz.pdp.rent_car_2.service.TelegramUserService;

import java.time.LocalDate;
import java.util.Map;

@Component
public class MessageHandler {

    private final TelegramUserService telegramUserService;
    private final MessageSender sender;
    private final KeyboardFactory keyboardFactory;
    private final UserActionService userActionService;

    public MessageHandler(TelegramUserService telegramUserService,
                          MessageSender sender,
                          KeyboardFactory keyboardFactory,
                          UserActionService userActionService) {
        this.telegramUserService = telegramUserService;
        this.sender = sender;
        this.keyboardFactory = keyboardFactory;
        this.userActionService = userActionService;
    }

    public void handleMessage(Message message, Map<Long, String> userStates, Map<String, Object> tempData) throws TelegramApiException {
        Long chatId = message.getChatId();
        String text = message.hasText() ? message.getText().trim() : "";
        String state = userStates.getOrDefault(chatId, "START");

        TelegramUser tgUser = telegramUserService.findByChatId(chatId);

        if ("/start".equals(text)) {
            handleStartCommand(chatId, tgUser, userStates);
            return;
        }

        processUserState(chatId, state, message, tgUser, userStates, tempData);
    }

    private void handleStartCommand(Long chatId, TelegramUser tgUser, Map<Long, String> userStates) throws TelegramApiException {
        if (tgUser != null) {
            userStates.put(chatId, "MAIN");
            sender.sendMessage(chatId, "Xush kelibsiz! Tanlang:", keyboardFactory.createUserMenuKeyboard());
        } else {
            userStates.put(chatId, "REGISTER_PHONE");
            sender.sendMessage(chatId, "Ro'yxatdan o'tish uchun telefon raqamingizni ulashing:", keyboardFactory.createPhoneShareKeyboard());
        }
    }

    private void processUserState(Long chatId, String state, Message message, TelegramUser tgUser,
                                  Map<Long, String> userStates, Map<String, Object> tempData) throws TelegramApiException {

        String text = message.hasText() ? message.getText() : "";
        String chatKey = chatId.toString();

        switch (state) {

            case "BOOKING_CAR_ID":
                userStates.put(chatId, "BOOKING_DATE");
                sender.sendMessage(chatId, "📅 Iltimos, bron boshlanish sanasini kiriting (YYYY-MM-DD):");
                break;

            case "BOOKING_DATE":
                LocalDate today = LocalDate.now();
                LocalDate pickupDate;

                try {
                    pickupDate = LocalDate.parse(text); // foydalanuvchi kiritgan sana
                } catch (Exception e) {
                    sender.sendMessage(chatId, "❌ Sana noto'g'ri formatda. Iltimos, YYYY-MM-DD formatida kiriting:");
                    return; // qaytadan so‘rash uchun
                }

                if (pickupDate.isBefore(today)) {
                    sender.sendMessage(chatId, "❌ Siz bugungi kundan oldingi sanani tanlay olmaysiz. Iltimos, to‘g‘ri sana kiriting:");
                    return;
                }

                tempData.put(chatId + "_pickup", text);
                userStates.put(chatId, "BOOKING_RETURN_DATE");
                sender.sendMessage(chatId, "📅 Iltimos, bron tugash sanasini kiriting (YYYY-MM-DD):");
                break;

            case "BOOKING_RETURN_DATE":

                String pickupText = (String) tempData.get(chatKey + "_pickup");
                Long bookingCarId = (Long) tempData.get(chatKey + "_carId");

                if (tgUser == null) {
                    sender.sendMessage(chatId, "Avval ro'yxatdan o'ting: /start");
                    return;
                }

                if (bookingCarId == null || pickupText == null) {
                    tempData.clear();
                    userStates.put(chatId, "MAIN");
                    sender.sendMessage(chatId,
                            "❌ Xatolik yuz berdi. Qaytadan urinib ko‘ring.",
                            keyboardFactory.createUserMenuKeyboard());
                    return;
                }

                pickupDate = LocalDate.parse(pickupText);
                LocalDate returnDateParsed;

                // 📅 FORMAT TEKSHIRISH
                try {
                    returnDateParsed = LocalDate.parse(text);
                } catch (Exception e) {
                    sender.sendMessage(chatId,
                            "❌ Sana noto‘g‘ri formatda.\n📅 Masalan: 2025-12-25\n" +
                                    "Iltimos, qayta kiriting:");
                    return;
                }

                // ⛔ LOGIK XATO
                if (!returnDateParsed.isAfter(pickupDate)) {
                    sender.sendMessage(chatId,
                            "❌ Tugash sanasi boshlanish sanasidan keyin bo‘lishi kerak.\n" +
                                    "📅 Qayta kiriting:");
                    return;
                }

                // 🚫 BAND BO‘LSA → BOSHDAN BOSHLAYMIZ
                try {
                    BookingDto booking = userActionService.createBooking(
                            chatId,
                            bookingCarId,
                            pickupText,
                            returnDateParsed.toString(),
                            tgUser.getId()
                    );

                    // ✅ SUCCESS
                    sender.sendBookingConfirmation(chatId, booking);

                    tempData.remove(chatKey + "_carId");
                    tempData.remove(chatKey + "_pickup");
                    userStates.put(chatId, "MAIN");
                    sender.sendMessage(chatId,
                            "✅ Asosiy menyu:",
                            keyboardFactory.createUserMenuKeyboard());

                } catch (IllegalStateException e) {

                    // 🔁 BOSHLANISH + TUGASHNI QAYTA SO‘RAYDI
                    tempData.remove(chatKey + "_pickup"); // ❗ eski sana o‘chdi
                    userStates.put(chatId, "BOOKING_DATE");

                    sender.sendMessage(chatId,
                            "⚠️ Ushbu mashina tanlangan sanalarda band.\n" +
                                    "📅 Iltimos, bron boshlanish sanasini qaytadan kiriting (YYYY-MM-DD):");
                }

                break;

            case "MAIN":
            default:
                if (tgUser == null) {
                    sender.sendMessage(chatId, "Avval ro'yxatdan o'ting: /start", (ReplyKeyboardMarkup) null);
                    return;
                }
                userActionService.processCommands(chatId, text, tgUser, userStates);
        }
    }
}
