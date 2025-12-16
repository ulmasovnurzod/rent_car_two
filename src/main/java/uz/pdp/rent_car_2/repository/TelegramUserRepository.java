package uz.pdp.rent_car_2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.rent_car_2.entity.TelegramUser;

import java.util.Optional;

@Repository
public interface  TelegramUserRepository extends JpaRepository<TelegramUser, Long> {
    Optional<TelegramUser> findByChatId(Long chatId);
    Optional<TelegramUser> findByPhoneNumber(String phoneNumber);
}
