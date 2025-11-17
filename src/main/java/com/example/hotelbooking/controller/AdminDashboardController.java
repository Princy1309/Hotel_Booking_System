package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private HotelRepository hotelRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private PaymentRepository paymentRepository;

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        long users = userRepository.count();
        long hotels = hotelRepository.count();
        long bookings = bookingRepository.count();
        long payments = paymentRepository.count();

        Double revenue = paymentRepository.findAll().stream()
                .filter(p -> p.getStatus().toString().equals("SUCCESS"))
                .mapToDouble(p -> p.getAmount().doubleValue())
                .sum();

        model.addAttribute("users", users);
        model.addAttribute("hotels", hotels);
        model.addAttribute("bookings", bookings);
        model.addAttribute("payments", payments);
        model.addAttribute("revenue", revenue);

        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        return "admin/users";
    }

    // Deactivate (soft-delete) user; admin can't deactivate themselves
    @PostMapping("/users/deactivate/{id}")
    public String deactivateUser(@PathVariable Long id, Authentication authentication, Model model) {
        String adminEmail = authentication.getName();
        var adminOpt = userRepository.findByEmail(adminEmail);
        if (adminOpt.isPresent() && adminOpt.get().getId().equals(id)) {
            model.addAttribute("error", "You cannot deactivate your own account.");
            return "redirect:/admin/users";
        }

        var uOpt = userRepository.findById(id);
        if (uOpt.isPresent()) {
            User u = uOpt.get();
            u.setEnabled(false);
            userRepository.save(u);
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/activate/{id}")
    public String activateUser(@PathVariable Long id) {
        var uOpt = userRepository.findById(id);
        if (uOpt.isPresent()) {
            User u = uOpt.get();
            u.setEnabled(true);
            userRepository.save(u);
        }
        return "redirect:/admin/users";
    }

    // ---------------- Bookings ----------------
    @GetMapping("/bookings")
    public String listBookings(Model model) {
        List<Booking> bookings = bookingRepository.findAll().stream()
                // defensive: sort by createdAt desc, putting nulls last
                .sorted(Comparator.comparing(
                        Booking::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());
        model.addAttribute("bookings", bookings);
        return "admin/bookings";
    }

    @PostMapping("/cancel/{id}")
    public String adminCancelBooking(@PathVariable Long id) {
        var opt = bookingRepository.findById(id);
        if (opt.isPresent()) {
            Booking b = opt.get();
            b.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(b);
        }
        return "redirect:/admin/bookings";
    }

    // ---------------- Payments ----------------
    @GetMapping("/payments")
    public String listPayments(Model model) {
        List<Payment> payments = paymentRepository.findAll().stream()
                .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                .collect(Collectors.toList());
        model.addAttribute("payments", payments);
        return "admin/payments";
    }

    // Optional: view single payment details
    @GetMapping("/payments/{id}")
    public String viewPayment(@PathVariable Long id, Model model) {
        var opt = paymentRepository.findById(id);
        if (opt.isEmpty())
            return "redirect:/admin/payments";
        model.addAttribute("payment", opt.get());
        return "admin/payment-view";
    }

    // Hotels page shortcut (redirects to existing /admin/hotels)
    @GetMapping("/hotels")
    public String hotels() {
        return "redirect:/admin/hotels";
    }
}
