package com.rentalapp.controller;

import com.rentalapp.dto.request.ListingRequest;
import com.rentalapp.dto.response.ListingResponse;
import com.rentalapp.service.ListingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    //POST - CREATE LISTING
    @PostMapping
    public ResponseEntity<ListingResponse> createListing(
            @Valid @RequestBody ListingRequest request,
            @AuthenticationPrincipal UserDetails userDetails
            ) {
        ListingResponse response = listingService.createListing(
                request,
                userDetails.getUsername() // This is the Email
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // -- GET SEARCH LISTINGS
    @GetMapping
    public ResponseEntity<Page<ListingResponse>> searchListings(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String roomType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
            ) {
        return ResponseEntity.ok(listingService.searchListings(
                city, minPrice, maxPrice, roomType, page, size
        ));
    }

    // --GET LISTING ID
    @GetMapping("/{id}")
    public ResponseEntity<ListingResponse> getListingById(@PathVariable String id) {
        return ResponseEntity.ok(listingService.getListingById(id));
    }

    // --GET ALL MY LISTING
    @GetMapping("/my")
    public ResponseEntity<List<ListingResponse>> getMyListing(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(listingService.getMyListings(userDetails.getUsername()));
    }


    // PUT update listing
    @PutMapping("/{id}")
    public ResponseEntity<ListingResponse> updateListing(@PathVariable String id,
                                                         @Valid @RequestBody ListingRequest request,
                                                         @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(listingService.updateListing(id, request, userDetails.getUsername()));
    }


    //DELETE - listing
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Void> deleteListing(@PathVariable String id,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        listingService.deleteListing(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

}
