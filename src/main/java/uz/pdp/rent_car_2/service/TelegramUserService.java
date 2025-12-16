package uz.pdp.rent_car_2.service;

import uz.pdp.rent_car_2.entity.TelegramUser;


public interface TelegramUserService {

    TelegramUser findByChatId(Long chatId);
    TelegramUser findByPhoneNumber(String phoneNumber);
    TelegramUser registerTelegramUser(Long chatId, String phone, String firstName, String lastName, String username);
}
