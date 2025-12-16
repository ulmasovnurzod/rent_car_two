package uz.pdp.rent_car_2.service;

import uz.pdp.rent_car_2.dto.UserCreateRequest;
import uz.pdp.rent_car_2.dto.UserDto;
import uz.pdp.rent_car_2.dto.UserUpdateRequest;
import uz.pdp.rent_car_2.entity.Users;

import java.util.List;

public interface UserService {
    UserDto createUser(UserCreateRequest request);
    UserDto getUserById(Long id);
    UserDto getUserByEmail(String email);
    List<UserDto> getAllUsers();
    UserDto updateUser(Long id, UserUpdateRequest request);
    void deleteUser(Long id);
    Users findByPhone(String phoneNumber);

}
