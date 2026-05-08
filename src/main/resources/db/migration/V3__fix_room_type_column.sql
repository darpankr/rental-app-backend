-- Step 1: Drop the default value that depends on booking_status enum
ALTER TABLE bookings ALTER COLUMN status DROP DEFAULT;

-- Step 2: Change both columns to VARCHAR
ALTER TABLE listings
    ALTER COLUMN room_type TYPE VARCHAR(50)
    USING room_type::text;

ALTER TABLE bookings
    ALTER COLUMN status TYPE VARCHAR(50)
    USING status::text;

-- Step 3: Restore the default as a plain string
ALTER TABLE bookings ALTER COLUMN status SET DEFAULT 'PENDING';

-- Step 4: Now safely drop the types
DROP TYPE IF EXISTS room_type;
DROP TYPE IF EXISTS booking_status;