package com.rentalapp.service;

import com.rentalapp.dto.request.BookingRequest;
import com.rentalapp.dto.response.BookingResponse;
import com.rentalapp.enums.BookingStatus;
import com.rentalapp.exception.ResourceNotFoundException;
import com.rentalapp.exception.UnauthorizedException;
import com.rentalapp.model.Booking;
import com.rentalapp.model.Listing;
import com.rentalapp.model.User;
import com.rentalapp.repository.BookingRepository;
import com.rentalapp.repository.ListingRepository;
import com.rentalapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;

    //CREATE BOOKING

    public BookingResponse createBooking(BookingRequest request, String renterEmail) {

        User renter = userRepository.findByEmail(renterEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

        Listing listing = listingRepository.findById(request.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (listing.getOwner().getEmail().equals(renterEmail)) {
            throw new IllegalArgumentException("You can not book your own listing");
        }

        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new IllegalArgumentException("End Date must be after start date");
        }

        long nights = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());

        BigDecimal totalPrice = listing.getPrice().multiply(BigDecimal.valueOf(nights));

        Booking booking = Booking.builder()
                .renter(renter)
                .listing(listing)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(BookingStatus.PENDING)
                .totalPrice(totalPrice)
                .build();
        Booking saved = bookingRepository.save(booking);
        bookingRepository.flush();
        return mapToResponse(saved);
    }

    //GET MY BOOKING
    public List<BookingResponse> getMyBookings(String renterEmail) {

        User user = userRepository.findByEmail(renterEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return bookingRepository.findByRenterId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    //GET BOOKING FOR MY LISTING
    public List<BookingResponse> getLandlordBookings(String ownerEmail) {
        User user = userRepository.findByEmail(ownerEmail).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        System.out.println("user id: "+user.getId());
        return bookingRepository.findByListingOwnerId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    //CONFIRM BOOKING
    public BookingResponse confirmBooking(String bookingId, String ownerEmail) {
        Booking booking = getBookingAndVerifyOwner(bookingId, ownerEmail);

        if(booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Only pending bookings can be confirmed");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        return mapToResponse(bookingRepository.save(booking));
    }

    //CANCEL BOOKING
    public BookingResponse cancelBooking(String bookingId, String userEmail) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        //Both render and landlord can cancel
        boolean isRenter = booking.getRenter().getEmail().equals(userEmail);
        boolean isOwner = booking.getListing().getOwner().getEmail().equals(userEmail);

        if (!isOwner && !isRenter) {
            throw new UnauthorizedException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalArgumentException("Can not cancel completed booking");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return mapToResponse(bookingRepository.save(booking));
    }

    // GET SINGLE BOOKING
    public BookingResponse getBookingById(String bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        boolean isRenter = booking.getRenter().getEmail().equals(userEmail);
        boolean isOwner = booking.getListing().getOwner().getEmail().equals(userEmail);

        if (!isOwner && !isRenter) {
            throw new UnauthorizedException("You are not authorized to view this booking");
        }

        return mapToResponse(booking);

    }

    //HELPER - VERIFY BOOKING OWNER
    public Booking getBookingAndVerifyOwner(String bookingId, String ownerEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getListing().getOwner().getEmail().equals(ownerEmail)) {
            throw new UnauthorizedException("Only the listing owner can perform this action");
        }

        return booking;
    }

    //HELPER - ENTITY DTO
    private BookingResponse mapToResponse(Booking booking) {
        long nights = ChronoUnit.DAYS.between(
                booking.getStartDate(),
                booking.getEndDate()
        );

        return BookingResponse.builder()
                .id(booking.getId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .status(booking.getStatus())
                .totalPrice(booking.getTotalPrice())
                .createdAt(booking.getCreatedAt())
                .nights(nights)
                .listingId(booking.getListing().getId())
                .listingTitle(booking.getListing().getTitle())
                .listingCity(booking.getListing().getCity())
                .listingAddress(booking.getListing().getAddress())
                .renterId(booking.getRenter().getId())
                .renterName(booking.getRenter().getName())
                .ownerId(booking.getListing().getOwner().getId())
                .ownerName(booking.getListing().getOwner().getName())
                .build();
    }
}
