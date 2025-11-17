package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.PaymentRepository;
import com.example.hotelbooking.service.BookingService;
import com.example.hotelbooking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/user")
public class UserDashboardController {

    @Autowired
    private UserService userService;
    @Autowired
    private BookingService bookingService;
    @Autowired
    private PaymentRepository paymentRepository;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        String email = authentication.getName();
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty())
            return "redirect:/login";
        User user = userOpt.get();

        // recent bookings (limit to 5)
        List<Booking> bookings = bookingService.findBookingsForUser(user.getId())
                .stream().limit(5).collect(Collectors.toList());

        // eagerly initialize nested lazy fields used by templates to avoid
        // LazyInitializationException
        bookings.forEach(b -> {
            if (b.getRoom() != null && b.getRoom().getHotel() != null) {
                // touch values
                b.getRoom().getHotel().getName();
                b.getRoom().getRoomNumber();
            }
        });

        // recent payments for this user's bookings (limit to 5)
        List<Payment> payments = paymentRepository.findAll().stream()
                .filter(p -> p.getBooking() != null && p.getBooking().getUser() != null
                        && p.getBooking().getUser().getId().equals(user.getId()))
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .limit(5)
                .collect(Collectors.toList());

        // summary metrics required by the new user dashboard template
        int totalBookings = bookingService.findBookingsForUser(user.getId()).size();
        long totalPayments = paymentRepository.findAll().stream()
                .filter(p -> p.getBooking() != null && p.getBooking().getUser() != null
                        && p.getBooking().getUser().getId().equals(user.getId()))
                .count();
        long activeBookings = bookingService.findBookingsForUser(user.getId()).stream()
                .filter(b -> b.getStatus() != null && b.getStatus().name().equals("CONFIRMED"))
                .count();

        model.addAttribute("user", user);
        model.addAttribute("bookings", bookings);
        model.addAttribute("payments", payments);

        // metrics for the UI cards
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("totalPayments", totalPayments);
        model.addAttribute("activeBookings", activeBookings);

        return "user/dashboard";
    }

    // Profile view
    @GetMapping("/profile")
    public String profileForm(Authentication authentication, Model model) {
        String email = authentication.getName();
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty())
            return "redirect:/login";
        model.addAttribute("user", userOpt.get());
        return "user/profile";
    }

    // Profile update (name, phone only — do not expose password here)
    @PostMapping("/profile")
    public String updateProfile(@ModelAttribute("user") User formUser,
            Authentication authentication, Model model) {
        String email = authentication.getName();
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty())
            return "redirect:/login";

        User user = userOpt.get();
        user.setName(formUser.getName());
        user.setPhone(formUser.getPhone());

        userService.save(user);

        model.addAttribute("success", "Profile updated.");
        model.addAttribute("user", user);
        return "user/profile";
    }

    // Quick link to show all bookings
    @GetMapping("/bookings")
    public String myBookings(Authentication authentication, Model model) {
        String email = authentication.getName();
        var userOpt = userService.findByEmail(email);
        if (userOpt.isEmpty())
            return "redirect:/login";

        var bookings = bookingService.findBookingsForUser(userOpt.get().getId());
        model.addAttribute("bookings", bookings);
        return "booking/my-bookings"; // reuse existing template
    }
}
