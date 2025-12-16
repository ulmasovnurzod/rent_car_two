package uz.pdp.rent_car_2.bot;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import uz.pdp.rent_car_2.dto.*;
import uz.pdp.rent_car_2.entity.Booking;
import uz.pdp.rent_car_2.entity.Car;
import uz.pdp.rent_car_2.entity.TelegramUser;
import uz.pdp.rent_car_2.enums.BookingStatus;
import uz.pdp.rent_car_2.repository.BookingRepository;
import uz.pdp.rent_car_2.service.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserActionService {

    private final BrandService brandService;
    private final ModelService modelService;
    private final CarService carService;
    private final BookingService bookingService;
    private final MessageSender sender;
    private final KeyboardFactory keyboardFactory;
    private final TelegramUserService telegramUserService;
    private final BookingRepository bookingRepository;


    public void showBrands(Long chatId) throws TelegramApiException {
        List<BrandDto> brands = brandService.getAllBrands();
        if (brands.isEmpty()) {
            sender.sendMessage(chatId, "Brendlar topilmadi ❌");
            return;
        }
        sender.sendMessage(chatId, "🚗 Brandni tanlang", keyboardFactory.createBrandsInlineKeyboard(brands));
    }

    public void showModels(Long chatId, Long brandId) throws TelegramApiException {
        List<ModelDto> models = modelService.getModelsByBrandId(brandId);
        if (models.isEmpty()) {
            sender.sendMessage(chatId, "Bu brand uchun modellar topilmadi ❌");
            return;
        }
        sender.sendMessage(chatId, "🚘 Modelni tanlang", keyboardFactory.createModelsInlineKeyboard(models, brandId));
    }

    public void showCars(Long chatId, Long modelId, Map<Long, String> userStates, Map<String, Object> tempData) throws TelegramApiException {
        // Modelga tegishli mashinalarni olish
        List<Car> cars = carService.findCarsByModelId(modelId);
        if (cars.isEmpty()) {
            sender.sendMessage(chatId, "Bu modelga mashinalar topilmadi ❌");
            return;
        }

        // Foydalanuvchi oldin tanlagan sanalarni olish
        LocalDate pickupDate = (LocalDate) tempData.get(chatId + "_pickupDate");
        LocalDate returnDate = (LocalDate) tempData.get(chatId + "_returnDate");
        if (pickupDate == null) pickupDate = LocalDate.now();
        if (returnDate == null) returnDate = pickupDate.plusDays(1);

        Long userId = (Long) tempData.get(chatId + "_userId"); // foydalanuvchi ID

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (Car car : cars) {
            CarDto c = carService.mapToDto(car);

            // Band sanalarni olish
            List<Booking> bookings = bookingRepository.findConflictingBookings(
                    car.getId(),
                    LocalDate.now(),
                    LocalDate.now().plusYears(1),
                    List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.ONGOING)
            );

            StringBuilder text = new StringBuilder("🚗 " + c.getBrandName() + " " + c.getModelName() + "\n" +
                    "💰 Narxi (kun): " + c.getPricePerDay() + "\n" +
                    "📍 Lokatsiya: " + c.getLocation() + "\n" +
                    "🆔 ID: " + c.getId() + "\n");

            if (bookings.isEmpty()) {
                text.append("📅 Bron qilinmagan");
            } else {
                text.append("📅 Band sanalar:\n");
                for (Booking b : bookings) {
                    text.append(b.getPickupDate().format(formatter))
                            .append(" → ")
                            .append(b.getReturnDate().format(formatter))
                            .append("\n");
                }
            }

            // Har doim bron qilish tugmasi bo‘lsin
            InlineKeyboardMarkup keyboard = keyboardFactory.createCarBookingButtonWithId(
                    c.getId(),
                    userId,
                    null,  // bookingId hali yo‘q
                    true   // har doim tugma ko‘rsatiladi
            );

            // Rasm mavjud bo‘lsa yuborish
            String image = c.getImages().isEmpty() ? null : c.getImages().get(0).getImageUrl();
            sender.sendPhoto(chatId, image, text.toString(), keyboard);
        }

        userStates.put(chatId, "CAR");
    }



    public void showMyBookings(Long chatId) throws TelegramApiException {
        // Telegram foydalanuvchini olish
        TelegramUser telegramUser = telegramUserService.findByChatId(chatId);

        if (telegramUser == null) {
            sender.sendMessage(chatId, "Ro'yxatdan o'tish uchun telegram raqamingizni kiriting");
            return;
        }

        // Foydalanuvchiga tegishli bronlar
        List<BookingDto> bookings = bookingService.getBookingsByTelegramUserId(chatId);

        if (bookings.isEmpty()) {
            sender.sendMessage(chatId, "Sizda bronlar yo‘q 📭");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (BookingDto booking : bookings) {
            String text = "🚗 Mashina: " + booking.getCarName() + "\n" +
                    "📅 Sana: " + booking.getPickupDate().format(formatter) +
                    " → " + booking.getReturnDate().format(formatter) + "\n" +
                    "💰 Narxi: " + booking.getTotalPrice() + "\n" +
                    "🆔 Bron ID: " + booking.getId();

            InlineKeyboardMarkup keyboard;

            // Agar bron CANCELLED bo'lsa, tugma ko'rsatilmaydi
            if (booking.getStatus() == BookingStatus.CANCELLED) {
                text += "\n❌ Bron bekor qilingan";
                keyboard = null; // tugma yo'q
            } else {
                // Bekor qilish tugmasi
                keyboard = keyboardFactory.createCancelBookingKeyboard(booking.getId());
            }

            sender.sendMessage(chatId, text, keyboard);
        }
    }

    public void cancelBooking(Long chatId, Long bookingId) throws TelegramApiException {
        // Bronni CANCELLED holatiga o‘tkazish
        bookingService.cancelBooking(bookingId);

        sender.sendMessage(chatId, "❌ Bron bekor qilindi");

        // Yangilangan bronlar ro‘yxatini ko‘rsatish
        showMyBookings(chatId);
    }


    public void processCommands(Long chatId, String command, TelegramUser tgUser, Map<Long, String> userStates) throws TelegramApiException {
        switch (command) {
            case "Brendlar" -> {
                userStates.put(chatId, "BRAND");
                showBrands(chatId);
            }
            case "Mening bronlarim" -> {
                userStates.put(chatId, "MY_BOOKINGS");
                showMyBookings(chatId);
            }
            default -> sender.sendMessage(chatId, "Noma’lum buyruq ❌", keyboardFactory.createUserMenuKeyboard());
        }
    }

    public void askStartDate(Long chatId) throws TelegramApiException {
        sender.sendMessage(chatId, "📅 Iltimos, bron boshlanish sanasini kiriting (YYYY-MM-DD):");
    }

    public BookingDto createBooking(Long chatId, Long carId, String pickupDate, String returnDate, Long userId) {
        BookingCreateRequest request = new BookingCreateRequest();
        request.setCarId(carId);
        request.setUserId(userId);
        request.setPickupDate(LocalDate.parse(pickupDate));
        request.setReturnDate(LocalDate.parse(returnDate));
        request.setPickupLocation("Default Location");
        request.setReturnLocation("Default Location");

        return bookingService.createBooking(request);
    }
}
