package uz.pdp.rent_car_2.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Map;

@Component
public class CallbackQueryHandler {

    private final UserActionService userActionService;
    private final MessageSender messageSender;
    private final KeyboardFactory keyboardFactory;

    public CallbackQueryHandler(UserActionService userActionService, MessageSender messageSender, KeyboardFactory keyboardFactory) {
        this.userActionService = userActionService;
        this.messageSender=messageSender;
        this.keyboardFactory = keyboardFactory;
    }

    public void handleCallbackQuery(
            CallbackQuery callbackQuery,
            Map<Long, String> userStates,
            Map<String, Object> tempData
    ) throws TelegramApiException {

        String data = callbackQuery.getData();
        Long chatId = callbackQuery.getMessage().getChatId();

        /* ================= BRAND → MODEL ================= */
        if (data.startsWith("SHOW_MODELS_")) {
            Long brandId = parseId(data);
            userStates.put(chatId, "MODEL");
            tempData.put(String.valueOf(chatId), brandId);
            userActionService.showModels(chatId, brandId);
        }

        /* ================= MODEL → CARS ================= */
        else if (data.startsWith("SHOW_CARS_")) {
            Long modelId = parseId(data);
            userStates.put(chatId, "CAR");
            tempData.put(String.valueOf(chatId), modelId);
            userActionService.showCars(chatId, modelId, userStates, tempData);
        }

        /* ================= BOOK CAR ================= */
        else if (data.startsWith("BOOK_CAR_")) {
            Long carId = parseId(data);
            userStates.put(chatId, "BOOKING_CONFIRM");
            tempData.put(chatId.toString() + "_carId", carId);

            InlineKeyboardMarkup keyboard = keyboardFactory.createBookingConfirmationKeyboard(carId);
            messageSender.sendMessage(chatId, "Bron qilasizmi?", keyboard);
        }

        else if (data.startsWith("CONFIRM_BOOKING_YES_")) {
            Long carId = parseId(data);
            userStates.put(chatId, "BOOKING_DATE");
            tempData.put(chatId.toString() + "_carId", carId);
            userActionService.askStartDate(chatId); // foydalanuvchi sanani kiritadi
        }
        else if (data.startsWith("CONFIRM_BOOKING_NO_")) {
            userStates.put(chatId, "MAIN");
            messageSender.sendMessage(chatId, "❌ Bron bekor qilindi", keyboardFactory.createUserMenuKeyboard());
        }

        /* ================= BACK HANDLING ================= */
        else if (data.equals("BACK_TO_BRANDS")) {
            userStates.put(chatId, "BRAND");
            userActionService.showBrands(chatId);
        } else if (data.startsWith("BACK_TO_MODELS_")) {
            Long brandId = parseId(data);
            userStates.put(chatId, "MODEL");
            tempData.put(String.valueOf(chatId), brandId);
            userActionService.showModels(chatId, brandId);
        } else if (data.equals("BACK_TO_MY_BOOKINGS")) {
            userStates.put(chatId, "MY_BOOKINGS");
            messageSender.sendBookingConfirmation(chatId, null);
            userActionService.showMyBookings(chatId);
        }

        /* ================= CANCEL BOOKING ================= */
        else if (data.startsWith("CANCEL_BOOKING_")) {
            Long bookingId = parseId(data);
            userActionService.cancelBooking(chatId, bookingId);
        }
    }

    private Long parseId(String data) {
        return Long.parseLong(data.replaceAll("\\D+", ""));
    }
}
