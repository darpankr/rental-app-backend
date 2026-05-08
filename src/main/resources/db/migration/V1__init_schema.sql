CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id          VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    avatar      VARCHAR(500),
    is_verified BOOLEAN DEFAULT FALSE,
    created_at  TIMESTAMP DEFAULT NOW()
);

CREATE TYPE room_type AS ENUM ('PRIVATE', 'SHARED', 'STUDIO', 'ENTIRE_PLACE');

CREATE TABLE listings (
    id          VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    title       VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    price       DECIMAL(10, 2) NOT NULL,
    city        VARCHAR(100) NOT NULL,
    address     VARCHAR(300) NOT NULL,
    latitude    DOUBLE PRECISION NOT NULL,
    longitude   DOUBLE PRECISION NOT NULL,
    room_type   room_type NOT NULL,
    available   BOOLEAN DEFAULT TRUE,
    owner_id    VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at  TIMESTAMP DEFAULT NOW()
);

CREATE TABLE listing_photos (
    listing_id  VARCHAR(36) REFERENCES listings(id) ON DELETE CASCADE,
    photo_url   VARCHAR(500) NOT NULL
);

CREATE TABLE listing_amenities (
    listing_id  VARCHAR(36) REFERENCES listings(id) ON DELETE CASCADE,
    amenity     VARCHAR(100) NOT NULL
);

CREATE TYPE booking_status AS ENUM ('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED');

CREATE TABLE bookings (
    id          VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    start_date  DATE NOT NULL,
    end_date    DATE NOT NULL,
    status      booking_status DEFAULT 'PENDING',
    total_price DECIMAL(10, 2) NOT NULL,
    renter_id   VARCHAR(36) NOT NULL REFERENCES users(id),
    listing_id  VARCHAR(36) NOT NULL REFERENCES listings(id),
    created_at  TIMESTAMP DEFAULT NOW()
);

CREATE TABLE reviews (
    id          VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    rating      INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment     TEXT NOT NULL,
    author_id   VARCHAR(36) NOT NULL REFERENCES users(id),
    listing_id  VARCHAR(36) NOT NULL REFERENCES listings(id),
    booking_id  VARCHAR(36) NOT NULL UNIQUE REFERENCES bookings(id),
    created_at  TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_listings_city ON listings(city);
CREATE INDEX idx_listings_owner ON listings(owner_id);
CREATE INDEX idx_bookings_renter ON bookings(renter_id);