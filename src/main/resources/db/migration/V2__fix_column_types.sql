-- Fix bookings total_price column type
ALTER TABLE bookings
    ALTER COLUMN total_price TYPE DECIMAL(10,2);

-- Fix listings price column type
ALTER TABLE listings
    ALTER COLUMN price TYPE DECIMAL(10,2);