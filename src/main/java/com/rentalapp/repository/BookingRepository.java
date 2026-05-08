package com.rentalapp.repository;

import com.rentalapp.model.Booking;
import com.rentalapp.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

    // Get all bookings made BY a renter
    // "Hey, show me all my bookings"
    List<Booking> findByRenterId(String renterId);

    // Get all bookings FOR a specific listing
    // "Hey, who has booked my room?"
    List<Booking> findByListingId(String listingId);

    // Get all bookings for all listings owned by a landlord
    // Navigates: Booking → Listing → Owner
    // Spring generates: JOIN listings ON bookings.listing_id = listings.id
    //                   WHERE listings.owner_id = ?
    List<Booking> findByListingOwnerId(String ownerId);

    // Get bookings by status for a renter
    // e.g. show only PENDING bookings
    List<Booking> findByRenterIdAndStatus(String renterId, BookingStatus status);
}