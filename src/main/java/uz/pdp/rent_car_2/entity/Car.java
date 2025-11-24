package uz.pdp.rent_car_2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "cars")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Car {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "model_id", nullable = false)
    private Model model;
    
    @Column(nullable = false)
    private Integer year;
    
    @Column(nullable = false)
    private String color;
    
    @Column(nullable = false)
    private String fuelType; // Petrol, Diesel, Electric, Hybrid
    
    @Column(nullable = false)
    private String transmission; // Manual, Automatic
    
    @Column(nullable = false)
    private Integer seatingCapacity;
    
    @Column(nullable = false)
    private BigDecimal pricePerDay;
    
    @Column(nullable = false)
    private String location;
    
    private Integer mileage;
    
    private String plateNumber;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private Boolean isAvailable = true;
    
    private Double rating = 0.0;
    
    private Integer totalRatings = 0;
    
    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CarImage> images;
    
    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL)
    private List<Booking> bookings;
    
    // Features
    private Boolean hasAirConditioning = false;
    private Boolean hasGps = false;
    private Boolean hasBluetoothAudio = false;
    private Boolean hasBackupCamera = false;
    private Boolean hasSunroof = false;
    private Boolean hasLeatherSeats = false;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
