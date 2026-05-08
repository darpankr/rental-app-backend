package com.rentalapp.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BookingRequest {

    @NotBlank(message = "Listing id is required")
    private String listingId;

    @NotNull(message = "Start Date is required")
    @Future(message = "Start Date must be in Future")
    private LocalDate startDate;

    @NotNull(message = "End Date is required")
    @Future(message = "End Date must be in future")
    private LocalDate endDate;
}
