package com.rentalapp.service;

import com.rentalapp.dto.request.ReviewRequest;
import com.rentalapp.dto.response.ReviewResponse;
import com.rentalapp.enums.BookingStatus;
import com.rentalapp.exception.ResourceNotFoundException;
import com.rentalapp.exception.UnauthorizedException;
import com.rentalapp.model.Booking;
import com.rentalapp.model.Listing;
import com.rentalapp.model.Review;
import com.rentalapp.model.User;
import com.rentalapp.repository.BookingRepository;
import com.rentalapp.repository.ListingRepository;
import com.rentalapp.repository.ReviewRepository;
import com.rentalapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    //CREATE REVIEW
    public ReviewResponse createReview(ReviewRequest request, String userEmail) {
        User author = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not Found"));

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getRenter().getId().equals(author.getId())) {
            throw new UnauthorizedException("Only the renter can leave a review");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "You can only review after complting a stay "+
                            "current status "+booking.getStatus()
            );
        }

        if (reviewRepository.existsByBookingId(request.getBookingId())) {
            throw new IllegalArgumentException("You have already reviewed this booking");
        }

        Review review = Review.builder()
                .author(author)
                .listing(booking.getListing())
                .booking(booking)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        Review saved = reviewRepository.save(review);
        return mapToResponse(saved);
    }

    //GET REVIEW FOR A LISTING
    public List<ReviewResponse> getReviewsByListing(String listingId) {

        return reviewRepository.findByListingId(listingId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    //GET REVIEW BY A USER
    public List<ReviewResponse> getReviewByUser(String userId) {
        return reviewRepository.findByAuthorId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    //GET AVG RATING FOR A LISTING
    public Double getAverageRating(String listingId) {
        Double avgRat = reviewRepository.findAverageRatingByListingId(listingId);
        return avgRat != null ? avgRat : 0.0;
    }

    //HELPER - ENTITY -> DTO
    private ReviewResponse mapToResponse(Review review) {
        return ReviewResponse.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .created_at(review.getCreatedAt())
                .authorId(review.getAuthor().getId())
                .authorName(review.getAuthor().getName())
                .listingId(review.getListing().getId())
                .listingTitle(review.getListing().getTitle())
                .bookingId(review.getBooking().getId())
                .build();
    }
}
