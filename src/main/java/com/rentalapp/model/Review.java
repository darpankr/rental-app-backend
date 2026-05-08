package com.rentalapp.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private Integer rating;       // 1 to 5 stars

    @Column(nullable = false, columnDefinition = "TEXT")
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)   // Many reviews → one author
    @JoinColumn(name = "author_id", nullable = false)
    private User author;                 // Who wrote the review

    @ManyToOne(fetch = FetchType.LAZY)   // Many reviews → one listing
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;             // Which listing was reviewed

    @OneToOne(fetch = FetchType.LAZY)    // One review → one booking
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;             // Proves the reviewer actually stayed

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}