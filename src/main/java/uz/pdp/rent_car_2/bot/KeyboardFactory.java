package uz.pdp.rent_car_2.bot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.*;
import uz.pdp.rent_car_2.dto.BrandDto;
import uz.pdp.rent_car_2.dto.ModelDto;
import java.util.ArrayList;
import java.util.List;

@Component
public class KeyboardFactory {

    public ReplyKeyboardMarkup createPhoneShareKeyboard() {
        KeyboardButton btn = KeyboardButton.builder()
                .text("Telefon raqamini ulashish")
                .requestContact(true)
                .build();

        KeyboardRow row = new KeyboardRow(List.of(btn));

        return ReplyKeyboardMarkup.builder()
                .resizeKeyboard(true)
                .oneTimeKeyboard(true)
                .keyboard(List.of(row))
                .build();
    }

    public ReplyKeyboardMarkup createUserMenuKeyboard() {
        KeyboardRow row1 = new KeyboardRow();
        row1.add("Brendlar");

        KeyboardRow row2 = new KeyboardRow();
        row2.add("Mening bronlarim");

        return ReplyKeyboardMarkup.builder()
                .resizeKeyboard(true)
                .keyboard(List.of(row1, row2))
                .build();
    }

    public InlineKeyboardMarkup createBrandsInlineKeyboard(List<BrandDto> brands) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();
        List<InlineKeyboardButton> row = new ArrayList<>();
        int count = 0;

        for (BrandDto b : brands) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(b.getName())
                    .callbackData("SHOW_MODELS_" + b.getId())
                    .build();

            row.add(button);
            count++;

            if (count % 5 == 0) {
                keyboard.add(new InlineKeyboardRow(new ArrayList<>(row)));
                row.clear();
            }
        }
        if (!row.isEmpty()) keyboard.add(new InlineKeyboardRow(row));

        return InlineKeyboardMarkup.builder()
                .keyboard(keyboard)
                .build();
    }

    public InlineKeyboardMarkup createModelsInlineKeyboard(List<ModelDto> models, Long brandId) {
        List<InlineKeyboardRow> keyboard = new ArrayList<>();
        List<InlineKeyboardButton> row = new ArrayList<>();
        int count = 0;

        for (ModelDto m : models) {
            InlineKeyboardButton button = InlineKeyboardButton.builder()
                    .text(m.getName())
                    .callbackData("SHOW_CARS_" + m.getId())
                    .build();
            row.add(button);
            count++;
            if (count % 5 == 0) {
                keyboard.add(new InlineKeyboardRow(new ArrayList<>(row)));
                row.clear();
            }
        }
        if (!row.isEmpty()) keyboard.add(new InlineKeyboardRow(row));

        keyboard.add(new InlineKeyboardRow(List.of(backButton("BACK_TO_BRANDS"))));

        return InlineKeyboardMarkup.builder().keyboard(keyboard).build();
    }

    public InlineKeyboardMarkup createCarBookingButtonWithId(Long carId, Long brandId, Long modelId, boolean isAvailable) {
        if (!isAvailable) {
            return createAlreadyBookedButton();
        }
        InlineKeyboardButton bookBtn = InlineKeyboardButton.builder()
                .text("📅 Bron qilish")
                .callbackData("BOOK_CAR_" + carId)
                .build();
        InlineKeyboardButton backBtn = backButton("BACK_TO_MODELS_" + brandId);

        return InlineKeyboardMarkup.builder()
                .keyboard(List.of(
                        new InlineKeyboardRow(List.of(bookBtn)),
                        new InlineKeyboardRow(List.of(backBtn))
                ))
                .build();
    }

    public InlineKeyboardMarkup createCancelBookingKeyboard(Long bookingId) {
        InlineKeyboardButton cancelBtn = InlineKeyboardButton.builder()
                .text("❌ Bronni bekor qilish")
                .callbackData("CANCEL_BOOKING_" + bookingId)
                .build();
        InlineKeyboardButton backBtn = backButton("BACK_TO_MY_BOOKINGS");

        return InlineKeyboardMarkup.builder()
                .keyboard(List.of(
                        new InlineKeyboardRow(List.of(cancelBtn)),
                        new InlineKeyboardRow(List.of(backBtn))
                ))
                .build();
    }

    private InlineKeyboardButton backButton(String callbackData) {
        return InlineKeyboardButton.builder()
                .text("⬅️ Orqaga")
                .callbackData(callbackData)
                .build();
    }

    public InlineKeyboardMarkup createAlreadyBookedButton() {
        InlineKeyboardButton backButton = InlineKeyboardButton.builder()
                .text("⬅️ Orqaga")
                .callbackData("BACK_TO_MODELS")
                .build();

        List<InlineKeyboardRow> rows = new ArrayList<>();
        rows.add(new InlineKeyboardRow(List.of(backButton)));

        return InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();
    }

    public InlineKeyboardMarkup createBookingConfirmationKeyboard(Long carId) {
        InlineKeyboardButton yesBtn = InlineKeyboardButton.builder()
                .text("✅ Ha")
                .callbackData("CONFIRM_BOOKING_YES_" + carId)
                .build();

        InlineKeyboardButton noBtn = InlineKeyboardButton.builder()
                .text("❌ Yo‘q")
                .callbackData("CONFIRM_BOOKING_NO_" + carId)
                .build();

        InlineKeyboardRow row = new InlineKeyboardRow();
        row.add(yesBtn);
        row.add(noBtn);

        List<InlineKeyboardRow> keyboard = new ArrayList<>();
        keyboard.add(row);

        return InlineKeyboardMarkup.builder()
                .keyboard(keyboard)
                .build();
    }

}
