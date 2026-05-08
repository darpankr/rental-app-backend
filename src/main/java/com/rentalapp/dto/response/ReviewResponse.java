package com.rentalapp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {

    private String id;
    private Integer rating;
    private String comment;
    private String authorId;
    private String authorName;
    private String listingId;
    private String listingTitle;
    private String bookingId;
    private LocalDateTime created_at;
}
