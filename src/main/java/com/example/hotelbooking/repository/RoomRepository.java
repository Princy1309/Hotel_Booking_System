package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotelId(Long hotelId);

    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId AND r.id NOT IN (" +
            " SELECT b.room.id FROM Booking b WHERE b.room.hotel.id = :hotelId " +
            " AND (:checkIn < b.checkOut AND :checkOut > b.checkIn) AND b.status <> 'CANCELLED' )")
    List<Room> findAvailableRoomsByHotelAndDateRange(@Param("hotelId") Long hotelId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut);
}
