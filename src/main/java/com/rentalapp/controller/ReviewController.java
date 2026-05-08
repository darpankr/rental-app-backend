package com.rentalapp.controller;

import com.rentalapp.dto.request.ReviewRequest;
import com.rentalapp.dto.response.ReviewResponse;
import com.rentalapp.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    // POST /api/reviews — submit a review
    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody ReviewRequest request,
                                                       @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.createReview(request, userDetails.getUsername()));
    }

    // GET /api/reviews/listing/{id} — reviews for a listing
    @GetMapping("/listing/{listingId}")
    public ResponseEntity<List<ReviewResponse>> getReviewByListing(@PathVariable String listingId) {
        return ResponseEntity.ok(reviewService.getReviewsByListing(listingId));
    }

    // GET /api/reviews/user/{id} — reviews by a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewResponse>> getReviewByUser(@PathVariable String userId) {
        return ResponseEntity.ok(reviewService.getReviewByUser(userId));
    }

    // GET /api/reviews/listing/{id}/average — average rating
    @GetMapping("/listing/{listingId}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable String listingId) {
        return ResponseEntity.ok(reviewService.getAverageRating(listingId));
    }

}
