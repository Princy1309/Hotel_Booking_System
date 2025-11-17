package com.example.hotelbooking.service.impl;

import com.example.hotelbooking.entity.*;
import com.example.hotelbooking.exception.BadRequestException;
import com.example.hotelbooking.exception.ConflictException;
import com.example.hotelbooking.exception.ResourceNotFoundException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.service.BookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private RoomRepository roomRepository;

    @Override
    public Booking createBooking(User user, Long roomId, LocalDate checkIn, LocalDate checkOut)
            throws IllegalArgumentException {
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            throw new BadRequestException("Invalid check-in / check-out dates");
        }

        var roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isEmpty())
            throw new ResourceNotFoundException("Room not found with id: " + roomId);

        // Check overlap
        long overlapping = bookingRepository.countOverlappingBookings(roomId, checkIn, checkOut);
        if (overlapping > 0) {
            throw new ConflictException("Room is not available for selected dates");
        }

        Room room = roomOpt.get();

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0)
            throw new IllegalArgumentException("Check-out must be after check-in");

        BigDecimal total = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = Booking.builder()
                .user(user)
                .room(room)
                .checkIn(checkIn)
                .checkOut(checkOut)
                .status(BookingStatus.PENDING)
                .totalAmount(total)
                .build();

        return bookingRepository.save(booking);
    }

    @Override
    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    @Override
    public List<Booking> findBookingsForUser(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public Booking cancelBooking(Long bookingId, User user) throws IllegalArgumentException {
        var opt = bookingRepository.findById(bookingId);
        if (opt.isEmpty())
            throw new IllegalArgumentException("Booking not found");

        Booking booking = opt.get();
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You are not allowed to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }
}
