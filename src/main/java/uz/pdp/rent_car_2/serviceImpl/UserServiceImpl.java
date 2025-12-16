package uz.pdp.rent_car_2.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.rent_car_2.dto.UserCreateRequest;
import uz.pdp.rent_car_2.dto.UserDto;
import uz.pdp.rent_car_2.dto.UserUpdateRequest;
import uz.pdp.rent_car_2.entity.Users;
import uz.pdp.rent_car_2.repository.UserRepository;
import uz.pdp.rent_car_2.service.UserService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserDto createUser(UserCreateRequest request) {
        // Email mavjudligini tekshirish (agar email bo'lsa)
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Password bo'sh bo'lsa, uni encode qilmasdan null qilib qo'yamiz
        String encodedPassword = null;
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            encodedPassword = passwordEncoder.encode(request.getPassword());
        }

        Users user = Users.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())          // Web foydalanuvchilar uchun
                .password(encodedPassword)          // Telegram foydalanuvchilar password null bo'lishi mumkin
                .phone(request.getPhone())          // Telegram foydalanuvchi uchun telefon yetarli
                .address(request.getAddress())
                .role(request.getRole())
                .isActive(true)
                .source(request.getSource())        // "WEB" yoki "TELEGRAM"
                .build();

        user = userRepository.save(user);
        return mapToDto(user);
    }


    @Override
    public UserDto getUserById(Long id) {
        Users user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user);
    }
    
    @Override
    public UserDto getUserByEmail(String email) {
        Users user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user);
    }
    
    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public UserDto updateUser(Long id, UserUpdateRequest request) {
        Users user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }
        if (request.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        
        user = userRepository.save(user);
        return mapToDto(user);
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }
    
    private UserDto mapToDto(Users user) {
        return UserDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .build();
    }


    @Override
    public Users findByPhone(String phoneNumber) {
        return (Users) userRepository.findByPhone(phoneNumber).orElse(null);
    }


}
