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



//    private static final Logger logger = LoggerFactory.getLogger(RentCarBot.class);
//
//    private final TelegramClient telegramClient;
//    private final BrandService brandService;
//    private final ModelService modelService;
//    private final CarService carService;
//    private final BookingService bookingService;
//    private final TelegramUserService telegramUserService;
//
//    @Getter
//    private final String botToken;
//    @Getter
//    private final String botUsername;
//
//    private final Map<Long, String> userStates = new ConcurrentHashMap<>();
//    private final Map<Long, Object> tempData = new ConcurrentHashMap<>();
//
//    public RentCarBot(BrandService brandService, ModelService modelService, CarService carService,
//                      BookingService bookingService, TelegramUserService telegramUserService,
//                      @Value("${telegram.bot.token}") String botToken,
//                      @Value("${telegram.bot.username}") String botUsername) {
//
//        this.brandService = brandService;
//        this.modelService = modelService;
//        this.carService = carService;
//        this.bookingService = bookingService;
//        this.telegramUserService = telegramUserService;
//
//        this.botToken = botToken;
//        this.botUsername = botUsername;
//
//        this.telegramClient = new OkHttpTelegramClient(botToken);
//    }
//
//    @PostConstruct
//    public void init() {
//        if (!StringUtils.hasText(botToken)) {
//            logger.error("Bot token is empty!");
//            throw new IllegalArgumentException("Bot token required.");
//        }
//        logger.info("RentCarBot initialized!");
//    }
//
//    @Override
//    public LongPollingUpdateConsumer getUpdatesConsumer() {
//        return updates -> {
//            for (Update update : updates) {
//                try {
//                    if (update.hasMessage()) {
//                        handleMessage(update.getMessage());
//                    } else if (update.hasCallbackQuery()) {
//                        handleCallbackQuery(update.getCallbackQuery()); // 🔥 MUHIM
//                    }
//                } catch (Exception e) {
//                    logger.error("Error processing update: {}", update, e);
//                }
//            }
//        };
//    }

//    private void handleMessage(Message message) throws TelegramApiException {
//        Long chatId = message.getChatId();
//        String text = message.hasText() ? message.getText().trim() : "";
//        String state = userStates.getOrDefault(chatId, "START");
//
//        TelegramUser tgUser = telegramUserService.findByChatId(chatId);
//
//        if ("/start".equals(text)) {
//            if (tgUser != null) {
//                userStates.put(chatId, "MAIN");
//                sendMessage(chatId, "Xush kelibsiz! Tanlang:", createUserMenuKeyboard());
//            } else {
//                userStates.put(chatId, "REGISTER_PHONE");
//                sendMessage(chatId, "Ro'yxatdan o'tish uchun telefon raqamingizni ulashing:", createPhoneShareKeyboard());
//            }
//            return;
//        }
//
//        processUserState(chatId, state, message, tgUser);
//    }
//
//    private void processUserState(Long chatId, String state, Message message, TelegramUser tgUser) throws TelegramApiException {
//        String text = message.hasText() ? message.getText() : "";
//
//        switch (state) {
//
//            case "REGISTER_PHONE":
//                String phone = null;
//                if (message.hasContact()) phone = message.getContact().getPhoneNumber();
//                else if (text.matches("\\+?\\d{10,12}")) phone = text;
//
//                if (phone == null) {
//                    sendMessage(chatId,
//                            "Iltimos, to'g'ri telefon raqamini kiriting yoki tugmani bosing.",
//                            createPhoneShareKeyboard()
//                    );
//                    return;
//                }
//
//                tgUser = telegramUserService.registerTelegramUser(
//                        chatId,
//                        phone,
//                        message.getFrom().getFirstName(),
//                        message.getFrom().getLastName(),
//                        message.getFrom().getUserName()
//                );
//
//                userStates.put(chatId, "MAIN");
//                sendMessage(chatId, "Ro'yxatdan muvaffaqiyatli o'tdingiz!", createUserMenuKeyboard());
//                return;
//
//            case "BOOKING_DATE":
//                try {
//                    Long carId = (Long) tempData.get(chatId);
//                    LocalDate pickup = LocalDate.parse(text);
//
//                    BookingCreateRequest req = BookingCreateRequest.builder()
//                            .userId(tgUser.getId())
//                            .carId(carId)
//                            .pickupDate(pickup)
//                            .returnDate(pickup.plusDays(1))
//                            .pickupLocation("Tashkent")
//                            .returnLocation("Tashkent")
//                            .build();
//
//                    BookingDto booking = bookingService.createBooking(req);
//
//                    sendMessage(chatId,
//                            "Bron muvaffaqiyatli yaratildi!\nID: " + booking.getId(),
//                            createUserMenuKeyboard()
//                    );
//
//                    resetState(chatId);
//
//                } catch (Exception e) {
//                    sendMessage(chatId, "Noto'g'ri sana formati! (YYYY-MM-DD)", null);
//                }
//                return;
//
//            default:
//                handleUserCommands(chatId, text, tgUser);
//        }
//    }
//
//    //    private void handleUserCommands(Long chatId, String command, TelegramUser tgUser) throws TelegramApiException {
////
////        if (tgUser == null) {
////            sendMessage(chatId, "Avval ro'yxatdan o'ting: /start", null);
////            return;
////        }
////
////        String state = userStates.getOrDefault(chatId, "MAIN");
////
////        switch (state) {
////
////            case "MAIN":
////                switch (command) {
////                    case "Brendlar":
////                        showBrands(chatId);
////                        break;
////                    case "Mashinalarni qidirish":
////                        userStates.put(chatId, "SEARCH_CAR");
////                        sendMessage(chatId, "Qidiruv so'zini kiriting (masalan: Chevrolet):", null);
////                        break;
////                    case "Mening bronlarim":
////                        showUserBookings(chatId, tgUser);
////                        break;
////                    default:
////                        sendMessage(chatId, "Noma’lum buyruq.", createUserMenuKeyboard());
////                }
////                break;
////
////            case "SELECT_BRAND":
////                BrandDto brand = brandService.findByName(command);
////                if (brand == null) {
////                    sendMessage(chatId, "Brend topilmadi. Qayta tanlang.", null);
////                    return;
////                }
////                showModels(chatId, brand.getId());
////                break;
////
////            case "SELECT_MODEL":
////                ModelDto model = modelService.findByName(command);
////                if (model == null) {
////                    sendMessage(chatId, "Model topilmadi.", null);
////                    return;
////                }
////                showCars(chatId, model);
////                break;
////
////            case "BOOKING_CAR_ID":
////                try {
////                    Long carId = Long.parseLong(command);
////                    tempData.put(chatId, carId);
////                    userStates.put(chatId, "BOOKING_DATE");
////                    sendMessage(chatId, "Bron sanasini kiriting (YYYY-MM-DD):", null);
////                } catch (Exception e) {
////                    sendMessage(chatId, "ID faqat raqam bo'lishi kerak.", null);
////                }
////                break;
////
////            case "SEARCH_CAR":
////                List<CarDto> carsFound = carService.searchCars(CarFilterDto.builder().location(command).build());
////                String carsText = carsFound.isEmpty() ? "Topilmadi." :
////                        carsFound.stream()
////                                .map(c -> "- " + c.getBrandName() + " " + c.getModelName() + " (ID: " + c.getId() + ")")
////                                .reduce("", (a, b) -> a + b + "\n");
////
////                sendMessage(chatId, carsText, createUserMenuKeyboard());
////                resetState(chatId);
////                break;
////        }
////    }
//    private void handleUserCommands(Long chatId, String command, TelegramUser tgUser) throws TelegramApiException {
//
//        if (tgUser == null) {
//            sendMessage(chatId, "Avval ro'yxatdan o'ting: /start", null);
//            return;
//        }
//
//        switch (command) {
//
//            case "Brendlar":
//                showBrands(chatId);
//                break;
//
//            case "Mashinalarni qidirish":
//                userStates.put(chatId, "SEARCH_CAR");
//                sendMessage(chatId, "Qidiruv so'zini kiriting (masalan: Chevrolet):", null);
//                break;
//
//            case "Mening bronlarim":
//                showUserBookings(chatId, tgUser);
//                break;
//
//            default:
//                // faqat booking ID yozilganda
//                if ("BOOKING_CAR_ID".equals(userStates.get(chatId))) {
//                    try {
//                        Long carId = Long.parseLong(command);
//                        tempData.put(chatId, carId);
//                        userStates.put(chatId, "BOOKING_DATE");
//                        sendMessage(chatId, "Bron sanasini kiriting (YYYY-MM-DD):", null);
//                    } catch (Exception e) {
//                        sendMessage(chatId, "ID faqat raqam bo'lishi kerak.", null);
//                    }
//                } else {
//                    sendMessage(chatId, "Noma’lum buyruq.", createUserMenuKeyboard());
//                }
//        }
//    }
//
//    private void showBrands(Long chatId) throws TelegramApiException {
//        List<BrandDto> brands = brandService.getAllBrands();
//        if (brands.isEmpty()) {
//            sendMessage(chatId, "Brendlar topilmadi.", null);
//            return;
//        }
//
//        for (BrandDto b : brands) {
//            String logoPath = b.getLogoUrl(); // Bu sizning local path yoki URL bo‘lishi mumkin
//            String caption = "⭐ " + b.getName() + "\n📌 " + b.getDescription();
//
//            SendPhoto photo;
//            if (logoPath != null && !logoPath.isBlank()) {
//                try {
//                    File file = new File(logoPath);
//                    InputFile inputFile;
//
//                    if (file.exists()) {
//                        // Local fayl
//                        inputFile = new InputFile(file);
//                    } else {
//                        // Internet URL
//                        inputFile = new InputFile(logoPath);
//                    }
//
//                    // Inline tugma yaratish
//                    InlineKeyboardMarkup markup = createInlineBrandKeyboard(b);
//
//                    photo = SendPhoto.builder()
//                            .chatId(chatId.toString())
//                            .photo(inputFile)
//                            .caption(caption)
//                            .replyMarkup(markup)
//                            .build();
//
//                    telegramClient.execute(photo);
//                } catch (TelegramApiException e) {
//                    logger.warn("Brand rasm yuborilmadi, faqat matn yuboriladi: {}", logoPath);
//                    sendMessage(chatId, caption, null);
//                }
//            } else {
//                sendMessage(chatId, caption, null);
//            }
//        }
//    }
//
//    private void showModels(Long chatId, Long brandId) throws TelegramApiException {
//        List<ModelDto> models = modelService.getModelsByBrandId(brandId);
//
//        if (models.isEmpty()) {
//            sendMessage(chatId, "Bu brendga tegishli modellar topilmadi.", null);
//            return;
//        }
//
//        List<InlineKeyboardRow> keyboard = new ArrayList<>();
//        List<InlineKeyboardButton> row = new ArrayList<>();
//        int count = 0;
//
//        for (ModelDto m : models) {
//            InlineKeyboardButton button = InlineKeyboardButton.builder()
//                    .text(m.getName())
//                    .callbackData("SHOW_CARS_" + m.getId()) // Keyingi bosish: mashinalar
//                    .build();
//            row.add(button);
//            count++;
//
//            if (count % 5 == 0) {
//                InlineKeyboardRow keyboardRow = new InlineKeyboardRow();
//                keyboardRow.addAll(row);
//                keyboard.add(keyboardRow);
//                row.clear();
//            }
//        }
//
//        if (!row.isEmpty()) {
//            InlineKeyboardRow keyboardRow = new InlineKeyboardRow();
//            keyboardRow.addAll(row);
//            keyboard.add(keyboardRow);
//        }
//
//        InlineKeyboardMarkup markup = InlineKeyboardMarkup.builder()
//                .keyboard(keyboard)
//                .build();
//
//        String caption = "Modellar ro'yxati (har qatorda 5 ta):";
//
//        SendMessage message = SendMessage.builder()
//                .chatId(chatId.toString())
//                .text(caption)
//                .replyMarkup(markup)
//                .build();
//        telegramClient.execute(message);
//    }
//
//    private void showCars(Long chatId, ModelDto model) throws TelegramApiException {
//
//        List<Car> cars = carService.findCarsByModelId(model.getId());
//
//        if (cars.isEmpty()) {
//            sendMessage(chatId, "Bu modelda mashinalar yo‘q.", createUserMenuKeyboard());
//            resetState(chatId);
//            return;
//        }
//
//        userStates.put(chatId, "BOOKING_CAR_ID");
//
//        for (Car car : cars) {
//
//            CarDto c = carService.mapToDto(car);
//
//            StringBuilder info = new StringBuilder();
//            info.append("🚗 *").append(c.getBrandName()).append(" ").append(c.getModelName()).append("*\n\n")
//                    .append("💵 Narxi: ").append(c.getPricePerDay() != null ? c.getPricePerDay() : "Noma’lum").append(" / kun\n")
//                    .append("⚙️ Yili: ").append(c.getYear() != null ? c.getYear() : "Noma’lum").append("\n")
//                    .append("🛢 Yoqilg‘i: ").append(c.getFuelType() != null ? c.getFuelType() : "Noma’lum").append("\n")
//                    .append("📍 Joylashuv: ").append(c.getLocation() != null ? c.getLocation() : "Noma’lum").append("\n")
//                    .append("🎨 Rang: ").append(c.getColor() != null ? c.getColor() : "Noma’lum").append("\n")
//                    .append("🚦 Transmission: ").append(c.getTransmission() != null ? c.getTransmission() : "Noma’lum").append("\n")
//                    .append("🪑 O‘tirish joylari: ").append(c.getSeatingCapacity() != null ? c.getSeatingCapacity() : "Noma’lum").append("\n")
//                    .append("📏 Mileage: ").append(c.getMileage() != null ? c.getMileage() : "Noma’lum").append("\n")
//                    .append("📄 Plate: ").append(c.getPlateNumber() != null ? c.getPlateNumber() : "Noma’lum").append("\n")
//                    .append("📌 Description: ").append(c.getDescription() != null ? c.getDescription() : "Noma’lum").append("\n");
//
//            // Features
//            if (c.getFeatures() != null) {
//                info.append("\n🔧 Features:\n");
//                CarFeaturesDto f = c.getFeatures();
//                if (Boolean.TRUE.equals(f.getHasAirConditioning())) info.append("- Air Conditioning\n");
//                if (Boolean.TRUE.equals(f.getHasGps())) info.append("- GPS\n");
//                if (Boolean.TRUE.equals(f.getHasBluetoothAudio())) info.append("- Bluetooth Audio\n");
//                if (Boolean.TRUE.equals(f.getHasBackupCamera())) info.append("- Backup Camera\n");
//                if (Boolean.TRUE.equals(f.getHasSunroof())) info.append("- Sunroof\n");
//                if (Boolean.TRUE.equals(f.getHasLeatherSeats())) info.append("- Leather Seats\n");
//            }
//
//            info.append("\n⭐ Rating: ").append(c.getRating() != null ? c.getRating() : "N/A")
//                    .append(" (").append(c.getTotalRatings() != null ? c.getTotalRatings() : 0).append(" ta ovoz)\n")
//                    .append("✅ Mavjudlik: ").append(Boolean.TRUE.equals(c.getIsAvailable()) ? "Ha" : "Yo‘q").append("\n\n");
//
//            boolean photoSent = false;
//
//            if (c.getImages() != null && !c.getImages().isEmpty()) {
//                for (ImageDto img : c.getImages()) {
//                    if (img.getImageUrl() == null || img.getImageUrl().isBlank()) continue;
//
//                    try {
//                        InputFile photoFile;
//
//                        // Internet URL bo‘lsa
//                        if (img.getImageUrl().startsWith("http://") || img.getImageUrl().startsWith("https://")) {
//                            photoFile = new InputFile(img.getImageUrl());
//                        } else {
//                            // Local resource bo‘lsa, ClassLoader orqali olish
//                            java.net.URL resource = getClass().getClassLoader().getResource(img.getImageUrl());
//                            if (resource == null) continue;
//                            photoFile = new InputFile(new File(resource.getFile()));
//                        }
//                        SendPhoto photo = SendPhoto.builder()
//                                .chatId(chatId.toString())
//                                .photo(photoFile)
//                                .caption(info.toString())
//                                .parseMode("Markdown")
//                                .build();
//
//                        telegramClient.execute(photo);
//                        photoSent = true;
//                        break; // faqat birinchi ishlaydigan rasm
//                    } catch (TelegramApiException e) {
//                        logger.warn("Car rasm yuborilmadi: {}", img.getImageUrl());
//                    }
//                }
//            }
//
//            if (!photoSent) {
//                sendMessage(chatId, info.toString(), null);
//            }
//
//            sendMessage(chatId,
//                    "Bron qilish uchun quyidagi tugmani bosing.",
//                    createCarBookingButtonWithId(c.getId()));
//        }
//    }
//
//    private void showUserBookings(Long chatId, TelegramUser user) throws TelegramApiException {
//        List<BookingDto> bookings = bookingService.getUserBookings(user.getId());
//        String text = bookings.isEmpty() ? "Bronlar yo‘q." :
//                bookings.stream()
//                        .map(b -> "- ID: " + b.getId() + ", Mashina ID: " + b.getCarId() + ", Sana: " + b.getPickupDate())
//                        .reduce("", (a, b) -> a + b + "\n");
//
//        sendMessage(chatId, text, createUserMenuKeyboard());
//    }
//
//    private ReplyKeyboardMarkup createPhoneShareKeyboard() {
//        KeyboardButton btn = KeyboardButton.builder()
//                .text("Telefon raqamini ulashish")
//                .requestContact(true)
//                .build();
//
//        KeyboardRow row = new KeyboardRow(List.of(btn));
//
//        return ReplyKeyboardMarkup.builder()
//                .resizeKeyboard(true)
//                .oneTimeKeyboard(true)
//                .keyboard(List.of(row))
//                .build();
//    }
//
//    private ReplyKeyboardMarkup createUserMenuKeyboard() {
//        KeyboardRow row1 = new KeyboardRow();
//        row1.add("Brendlar");
//        row1.add("Mashinalarni qidirish");
//
//        KeyboardRow row2 = new KeyboardRow();
//        row2.add("Mening bronlarim");
//
//        return ReplyKeyboardMarkup.builder()
//                .resizeKeyboard(true)
//                .keyboard(List.of(row1, row2))
//                .build();
//    }
//
//
//    private InlineKeyboardMarkup createInlineBrandKeyboard(BrandDto brand) {
//        InlineKeyboardButton button = InlineKeyboardButton.builder()
//                .text("Modellar ro‘yxati")
//                .callbackData("SHOW_MODELS_" + brand.getId())
//                .build();
//
//        // InlineKeyboardRow yaratish
//        InlineKeyboardRow row = new InlineKeyboardRow();
//        row.add(button);
//
//        // InlineKeyboardMarkup ga row qo‘shish
//        return InlineKeyboardMarkup.builder()
//                .keyboard(Collections.singletonList(row)) // List<InlineKeyboardRow>
//                .build();
//    }
//
//    private void handleCallbackQuery(CallbackQuery callbackQuery) throws TelegramApiException {
//        String data = callbackQuery.getData(); // Masalan: "SHOW_MODELS_3"
//        Long chatId = callbackQuery.getMessage().getChatId();
//
//        if (data.startsWith("SHOW_MODELS_")) {
//            Long brandId = Long.parseLong(data.split("_")[2]); // Brand ID ni olish
//            showModels(chatId, brandId); // Shu yerda modellar chiqadi
//        }
//
//        // boshqa callback lar uchun else if qo'shish mumkin
//    }
//
//    private ReplyKeyboardMarkup createCarBookingButtonWithId(Long carId) {
//        KeyboardRow row = new KeyboardRow();
//        row.add(carId.toString()); // id orqali booking boshlash
//        return ReplyKeyboardMarkup.builder().resizeKeyboard(true).keyboard(List.of(row)).build();
//    }
//
//    private void sendMessage(Long chatId, String text, ReplyKeyboardMarkup kb) throws TelegramApiException {
//        SendMessage msg = SendMessage.builder()
//                .chatId(chatId.toString())
//                .text(text)
//                .build();
//        if (kb != null) msg.setReplyMarkup(kb);
//        telegramClient.execute(msg);
//    }
//
//    private void resetState(Long chatId) {
//        userStates.put(chatId, "MAIN");
//        tempData.remove(chatId);
//    }
}