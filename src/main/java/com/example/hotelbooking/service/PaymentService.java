package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.Payment;

public interface PaymentService {
    Payment simulatePayment(Long bookingId);
}
