package com.rentalapp.dto.response;

import com.rentalapp.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookingResponse {

    private String id;
    private LocalDate startDate;
    private LocalDate endDate;
    private BookingStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;

    private String listingId;
    private String listingTitle;
    private String listingCity;
    private String listingAddress;

    private String renterId;
    private String renterName;

    private String ownerId;
    private String ownerName;

    private long nights;
}
