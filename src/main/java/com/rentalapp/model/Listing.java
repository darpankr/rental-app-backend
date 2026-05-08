package com.rentalapp.model;

import com.rentalapp.enums.RoomType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "listings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Listing {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")  // TEXT allows long descriptions
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private Double latitude;   // For map view

    @Column(nullable = false)
    private Double longitude;  // For map view

    @ElementCollection         // Stores a list of strings in a separate table
    @CollectionTable(
            name = "listing_photos",
            joinColumns = @JoinColumn(name = "listing_id")
    )
    @Column(name = "photo_url")
    private List<String> photos;

    @ElementCollection
    @CollectionTable(
            name = "listing_amenities",
            joinColumns = @JoinColumn(name = "listing_id")
    )
    @Column(name = "amenity")
    private List<String> amenities;

    @Enumerated(EnumType.STRING)              // Store enum as string in DB
    @Column(name = "room_type", nullable = false)
    private RoomType roomType;

    @Column(nullable = false)
    private boolean available = true;

    @ManyToOne(fetch = FetchType.LAZY)        // Many listings → one owner
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL)
    private List<Review> reviews;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL)
    private List<Booking> bookings;
}