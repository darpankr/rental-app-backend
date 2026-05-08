package com.rentalapp.service;

import com.rentalapp.dto.request.ListingRequest;
import com.rentalapp.dto.response.ListingResponse;
import com.rentalapp.exception.ResourceNotFoundException;
import com.rentalapp.exception.UnauthorizedException;
import com.rentalapp.model.Listing;
import com.rentalapp.model.User;
import com.rentalapp.repository.ListingRepository;
import com.rentalapp.repository.ReviewRepository;
import com.rentalapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    public ListingResponse createListing(ListingRequest request, String userEmail) {
        //Load the logged-in User
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));

        //Step 2: Build listing entity from request
        Listing listing = Listing.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .city(request.getCity())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .roomType(request.getRoomType())
                .photos(request.getPhotos())
                .amenities(request.getAmenities())
                .available(true)
                .owner(owner) //Linked to the logged-in User
                .build();

        // Step 3: Save to DB
        Listing saved = listingRepository.save(listing);

        // Step 4: Return response DTO
        return mapToResponse(saved);
    }

    //--- GET ALL ----
    @Transactional
    public Page<ListingResponse> searchListings(String city, Double minPrice, Double maxPrice, String roomType, int page, int size) {
        // Build Pageable
        Pageable pageable = PageRequest.of(
                page, size, Sort.by("createdAt").descending()
        );

        return listingRepository
                .searchListings(city, minPrice, maxPrice, roomType, pageable)
                .map(this::mapToResponse);
    }


    // --- GET ONE ----

    @Transactional
    public ListingResponse getListingById(String id) {

        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not Found"));


        return mapToResponse(listing);
    }


    // -- UPDATE LISTING ---

    public ListingResponse updateListing(String id, ListingRequest request, String userEmail) {

        // Find Listings
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not Found"));

        if (!listing.getOwner().getEmail().equals(userEmail)) {
            throw new UnauthorizedException("You can only update your listings");
        }

        listing.setTitle(request.getTitle());
        listing.setDescription(request.getDescription());
        listing.setPrice(request.getPrice());
        listing.setCity(request.getCity());
        listing.setAddress(request.getAddress());
        listing.setLatitude(request.getLatitude());
        listing.setLongitude(request.getLongitude());
        listing.setRoomType(request.getRoomType());
        listing.setPhotos(request.getPhotos());
        listing.setAmenities(request.getAmenities());

        Listing updated = listingRepository.save(listing);

        return mapToResponse(updated);
    }


    //-- Delete Listing -------
    public void deleteListing(String id, String userEmail) {
        Listing listing = listingRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Listing not Found"));

        // Check ownerShip
        if (!listing.getOwner().getEmail().equals(userEmail)) {
            throw new UnauthorizedException("You can only delete your own listings");
        }


        listingRepository.delete(listing);
    }


    // -- GET MY LISTINGS---------

    @Transactional
    public List<ListingResponse> getMyListings(String userEmail) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return listingRepository.findByOwnerId(owner.getId())
                .stream().map(this::mapToResponse).toList();
    }


    // -- Helper: Covert Entity to DTO
    private ListingResponse mapToResponse(Listing listing) {
        Double avgRating = reviewRepository.findAverageRatingByListingId(listing.getId());

        int totalReviews = reviewRepository.findByListingId(listing.getId()).size();

        List<String> photos = listing.getPhotos() != null ? new ArrayList<>(listing.getPhotos()) : new ArrayList<>();
        List<String> amenities = listing.getAmenities() != null ? new ArrayList<>(listing.getAmenities()) : new ArrayList<>();

        return ListingResponse.builder()
                .id(listing.getId())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .price(listing.getPrice())
                .city(listing.getCity())
                .address(listing.getAddress())
                .latitude(listing.getLatitude())
                .longitude(listing.getLongitude())
                .roomType(listing.getRoomType())
                .available(listing.isAvailable())
                .photos(photos)
                .amenities(amenities)
                .createdAt(listing.getCreatedAt())
                .ownerId(listing.getOwner().getId())
                .ownerName(listing.getOwner().getName())
                .ownerAvatar(listing.getOwner().getAvatar())
                .averageRating(avgRating)
                .totalReviews(totalReviews)
                .build();
    }
}
