package com.example.hotelbooking.service.impl;

import com.example.hotelbooking.entity.*;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.PaymentRepository;
import com.example.hotelbooking.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Override
    public Payment simulatePayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        // If already paid return existing
        return paymentRepository.findByBookingId(bookingId).orElseGet(() -> {
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            Payment payment = Payment.builder()
                    .booking(booking)
                    .amount(booking.getTotalAmount())
                    .transactionId("SIM-" + UUID.randomUUID())
                    .status(PaymentStatus.SUCCESS)
                    .createdAt(LocalDateTime.now())
                    .build();
            return paymentRepository.save(payment);
        });
    }
}
