package uz.pdp.rent_car_2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "telegram_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TelegramUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_id", nullable = false, unique = true)
    private Long chatId;

    @Column(name = "phone_number", unique = true)
    private String phoneNumber;

    @Column(name = "user_id")
    private Long userId;  // ixtiyoriy bog‘lanish

    private String firstName;
    private String lastName;
    private String username;

    private String currentState;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
