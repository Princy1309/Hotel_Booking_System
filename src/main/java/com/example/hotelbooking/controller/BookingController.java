package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.service.BookingService;
import com.example.hotelbooking.service.UserService;
import com.example.hotelbooking.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;
    @Autowired
    private UserService userService;
    @Autowired
    private HotelService hotelService;

    @GetMapping("/new")
    public String newBookingForm(@RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            Authentication authentication,
            Model model) {
        var roomOpt = hotelService.findRoomById(roomId);
        if (roomOpt.isEmpty())
            return "redirect:/search";

        var room = roomOpt.get();

        // validate dates quickly and show friendly message if invalid
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            model.addAttribute("error", "Invalid check-in / check-out dates. Please choose valid dates.");
            model.addAttribute("room", room);
            return "booking/confirm";
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights <= 0) {
            model.addAttribute("error", "Check-out must be after check-in.");
            model.addAttribute("room", room);
            return "booking/confirm";
        }

        // compute total price server-side to avoid complex template expressions
        java.math.BigDecimal pricePerNight = room.getPricePerNight() == null ? java.math.BigDecimal.ZERO
                : room.getPricePerNight();
        java.math.BigDecimal total = pricePerNight.multiply(java.math.BigDecimal.valueOf(nights));

        model.addAttribute("room", room);
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);
        model.addAttribute("nights", nights);
        model.addAttribute("total", total);

        return "booking/confirm";
    }

    @PostMapping("/create")
    public String createBooking(@RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            Authentication authentication,
            Model model) {

        String email = authentication.getName();
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty())
            return "redirect:/login";

        try {
            Booking booking = bookingService.createBooking(userOpt.get(), roomId, checkIn, checkOut);
            // Redirect to payment (simulated) page - we'll implement real payments later
            return "redirect:/payment/simulate?bookingId=" + booking.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            // reload confirmation page with error
            var roomOpt = hotelService.findRoomById(roomId);
            roomOpt.ifPresent(r -> model.addAttribute("room", r));
            model.addAttribute("checkIn", checkIn);
            model.addAttribute("checkOut", checkOut);
            return "booking/confirm";
        }
    }

    @GetMapping("/my")
    public String myBookings(Authentication authentication, Model model) {
        String email = authentication.getName();
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty())
            return "redirect:/login";
        var bookings = bookingService.findBookingsForUser(userOpt.get().getId());
        model.addAttribute("bookings", bookings);
        return "booking/my-bookings";
    }

    @PostMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, Authentication authentication, Model model) {
        String email = authentication.getName();
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty())
            return "redirect:/login";

        try {
            bookingService.cancelBooking(id, userOpt.get());
            return "redirect:/bookings/my";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "booking/my-bookings";
        }
    }
}
