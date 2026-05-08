package com.rentalapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.List;


@Entity                    // Tells Spring this class maps to a DB table
@Table(name = "users")     // Maps to the "users" table we created in SQL
@Getter                    // Lombok: auto-generates all getters
@Setter                    // Lombok: auto-generates all setters
@NoArgsConstructor         // Lombok: generates empty constructor
@AllArgsConstructor        // Lombok: generates constructor with all fields
@Builder                   // Lombok: lets us do User.builder().name("x").build()
public class User {

    @Id         //primary key
    @GeneratedValue(strategy = GenerationType.UUID)     //Auto generated
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String avatar;

    @Column(name = "is_verified")
    private boolean isVerified;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    private List<Listing> listings;

    @OneToMany(mappedBy = "renter", cascade = CascadeType.ALL)
    private List<Booking> bookings;
}
