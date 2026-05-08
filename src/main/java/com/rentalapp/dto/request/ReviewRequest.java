package com.rentalapp.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotBlank(message = "Booking id is required")
    private String bookingId;

    @NotNull(message = "Please add the rating")
    @Min(value = 1, message = "rating must be at least 1")
    @Max(value = 5, message = "rating can not exceed 5")
    private int rating;

    @NotBlank(message = "Please add comment")
    @Size(min = 10, message = "Comment must be at least 10 char")
    private String comment;
}
