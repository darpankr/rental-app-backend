package com.rentalapp.repository;

import com.rentalapp.model.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, String> {

    // Find all listings by a specific owner
    List<Listing> findByOwnerId(String ownerId);

    // Search listings with optional filters
    // This is a custom JPQL query (Java version of SQL)
    @Query("""
    SELECT l FROM Listing l
    WHERE (:city IS NULL OR l.city = :city)
    AND (:minPrice IS NULL OR l.price >= :minPrice)
    AND (:maxPrice IS NULL OR l.price <= :maxPrice)
    AND (:roomType IS NULL OR CAST(l.roomType AS string) = :roomType)
    AND l.available = true
""")
    Page<Listing> searchListings(
            @Param("city") String city,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("roomType") String roomType,
            Pageable pageable
    );

    // Find listings within a map bounding box (for map view)
    @Query("""
        SELECT l FROM Listing l
        WHERE l.latitude BETWEEN :minLat AND :maxLat
        AND l.longitude BETWEEN :minLng AND :maxLng
        AND l.available = true
    """)
    List<Listing> findWithinBoundingBox(
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );
}
