package uz.pdp.rent_car_2.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import uz.pdp.rent_car_2.entity.TelegramUser;
import uz.pdp.rent_car_2.repository.TelegramUserRepository;
import uz.pdp.rent_car_2.service.TelegramUserService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TelegramUserServiceImpl implements TelegramUserService {

    private final TelegramUserRepository repository;

    @Override
    public TelegramUser findByChatId(Long chatId) {
        return repository.findByChatId(chatId).orElse(null);
    }

    @Override
    public TelegramUser findByPhoneNumber(String phoneNumber) {
        return repository.findByPhoneNumber(phoneNumber).orElse(null);
    }

    public TelegramUser registerTelegramUser(Long chatId, String phone, String firstName, String lastName, String username) {
        // Avval bazada shunday chatId bormi tekshirish
        TelegramUser existingUser = repository.findByChatId(chatId).orElse(null);
        if (existingUser != null) {
            // Agar foydalanuvchi avval ro'yxatdan o'tgan bo'lsa, ma'lumotlarni yangilash
            existingUser.setPhoneNumber(phone);
            existingUser.setFirstName(firstName != null ? firstName : existingUser.getFirstName());
            existingUser.setLastName(lastName != null ? lastName : existingUser.getLastName());
            existingUser.setUsername(username != null ? username : existingUser.getUsername());
            existingUser.setCurrentState("MAIN");
            existingUser.setUpdatedAt(LocalDateTime.now());
            return repository.save(existingUser);
        }

        // Yangi foydalanuvchi yaratish
        TelegramUser user = TelegramUser.builder()
                .chatId(chatId)
                .phoneNumber(phone)
                .firstName(firstName != null ? firstName : "")
                .lastName(lastName != null ? lastName : "")
                .username(username != null ? username : "")
                .currentState("MAIN")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return repository.save(user);
    }

}
