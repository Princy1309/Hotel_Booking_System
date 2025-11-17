package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingService {
    Booking createBooking(User user, Long roomId, LocalDate checkIn, LocalDate checkOut)
            throws IllegalArgumentException;

    Optional<Booking> findById(Long id);

    List<Booking> findBookingsForUser(Long userId);

    Booking cancelBooking(Long bookingId, User user) throws IllegalArgumentException;
}
