package com.rentalapp.dto.response;

import com.rentalapp.enums.RoomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingResponse {

    private String id;
    private String title;
    private String description;
    private BigDecimal price;
    private String city;
    private String address;
    private Double latitude;
    private Double longitude;
    private RoomType roomType;
    private boolean available;
    private List<String> photos;
    private List<String> amenities;
    private LocalDateTime createdAt;

    // Owner info (just enough, not the whole User object)
    private String ownerId;
    private String ownerName;
    private String ownerAvatar;

    // Review stats
    private Double averageRating;
    private Integer totalReviews;
}