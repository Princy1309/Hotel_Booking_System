package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;

import java.util.List;
import java.util.Optional;

public interface HotelService {
    List<Hotel> findAll();

    Optional<Hotel> findById(Long id);

    Hotel save(Hotel hotel);

    void deleteById(Long id);

    List<Hotel> findByCity(String city);

    // Room related
    Room saveRoom(Room room);

    void deleteRoomById(Long id);

    List<Room> findRoomsByHotelId(Long hotelId);

    Optional<Room> findRoomById(Long id);

    List<com.example.hotelbooking.entity.Room> findAvailableRooms(Long hotelId, java.time.LocalDate checkIn,
            java.time.LocalDate checkOut);

}
