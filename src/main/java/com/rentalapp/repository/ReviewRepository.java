package com.rentalapp.repository;

import com.rentalapp.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, String> {

    // Get all reviews for a specific listing
    // Used on the listing detail page to show reviews
    List<Review> findByListingId(String listingId);

    // Check if a booking has already been reviewed
    // Prevents a renter from submitting two reviews for same booking
    boolean existsByBookingId(String bookingId);

    // Get all reviews written by a specific user
    List<Review> findByAuthorId(String authorId);

    // Get average rating for a listing
    // AVG() is a SQL aggregate function
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.listing.id = :listingId")
    Double findAverageRatingByListingId(@Param("listingId") String listingId);
}