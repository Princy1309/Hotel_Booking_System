package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/simulate")
    public String simulate(@RequestParam Long bookingId, Model model) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElse(null);

        if (booking == null) {
            model.addAttribute("error", "Booking not found");
            return "payment/pay-result";
        }

        Payment payment = paymentService.simulatePayment(bookingId);
        model.addAttribute("payment", payment);
        model.addAttribute("booking", booking);
        return "payment/pay-result";
    }
}
