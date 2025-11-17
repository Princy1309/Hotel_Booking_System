package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find bookings for a room that overlap a given date range
    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId AND " +
            "(:checkIn < b.checkOut AND :checkOut > b.checkIn) AND b.status <> 'CANCELLED'")
    List<Booking> findOverlappingBookings(@Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut);

    // Count overlapping bookings (convenience)
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.id = :roomId AND " +
            "(:checkIn < b.checkOut AND :checkOut > b.checkIn) AND b.status <> 'CANCELLED'")
    long countOverlappingBookings(@Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut);

    // Find bookings for a user ordered by createdAt desc
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
}
