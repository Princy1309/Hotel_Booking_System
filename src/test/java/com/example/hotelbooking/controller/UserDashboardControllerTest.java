package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.*;
import com.example.hotelbooking.repository.PaymentRepository;
import com.example.hotelbooking.service.BookingService;
import com.example.hotelbooking.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class UserDashboardControllerTest {

    @InjectMocks
    private UserDashboardController controller;

    @Mock
    private UserService userService;
    @Mock
    private BookingService bookingService;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private Authentication authentication;
    @Mock
    private Model model;

    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = User.builder().id(1L).email("test@example.com").name("Test User").build();
    }

    @Test
    void testDashboard_UserExists_ReturnsDashboard() {
        when(authentication.getName()).thenReturn("test@example.com");
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        Booking booking = Booking.builder().id(1L).user(user).status(BookingStatus.CONFIRMED)
                .checkIn(LocalDate.now()).checkOut(LocalDate.now().plusDays(2))
                .totalAmount(BigDecimal.valueOf(200)).build();
        Room room = Room.builder().id(1L).roomNumber("101").hotel(Hotel.builder().id(1L).name("Hotel A").build())
                .build();
        booking.setRoom(room);
        when(bookingService.findBookingsForUser(user.getId())).thenReturn(List.of(booking));

        Payment payment = Payment.builder().id(1L).booking(booking).amount(BigDecimal.valueOf(200))
                .status(PaymentStatus.SUCCESS).createdAt(LocalDateTime.now()).build();
        when(paymentRepository.findAll()).thenReturn(List.of(payment));

        String view = controller.dashboard(authentication, model);

        assertEquals("user/dashboard", view);
        verify(model).addAttribute("user", user);
        verify(model).addAttribute(eq("bookings"), anyList());
        verify(model).addAttribute(eq("payments"), anyList());
        verify(model).addAttribute(eq("totalBookings"), eq(1));
        verify(model).addAttribute(eq("totalPayments"), eq(1L));
        verify(model).addAttribute(eq("activeBookings"), eq(1L));
    }

    @Test
    void testDashboard_UserNotFound_RedirectsToLogin() {
        when(authentication.getName()).thenReturn("unknown@example.com");
        when(userService.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        String view = controller.dashboard(authentication, model);
        assertEquals("redirect:/login", view);
    }

    @Test
    void testProfileForm_UserExists_ReturnsProfile() {
        when(authentication.getName()).thenReturn("test@example.com");
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        String view = controller.profileForm(authentication, model);
        assertEquals("user/profile", view);
        verify(model).addAttribute("user", user);
    }

    @Test
    void testProfileForm_UserNotFound_RedirectsToLogin() {
        when(authentication.getName()).thenReturn("unknown@example.com");
        when(userService.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        String view = controller.profileForm(authentication, model);
        assertEquals("redirect:/login", view);
    }

    @Test
    void testUpdateProfile_UserExists_ReturnsProfileWithSuccess() {
        when(authentication.getName()).thenReturn("test@example.com");
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        User formUser = new User();
        formUser.setName("Updated Name");
        formUser.setPhone("123456789");

        String view = controller.updateProfile(formUser, authentication, model);

        assertEquals("user/profile", view);
        verify(userService).save(user);
        verify(model).addAttribute("success", "Profile updated.");
        assertEquals("Updated Name", user.getName());
        assertEquals("123456789", user.getPhone());
    }

    @Test
    void testUpdateProfile_UserNotFound_RedirectsToLogin() {
        when(authentication.getName()).thenReturn("unknown@example.com");
        when(userService.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        String view = controller.updateProfile(new User(), authentication, model);
        assertEquals("redirect:/login", view);
    }

    @Test
    void testMyBookings_UserExists_ReturnsBookingsView() {
        when(authentication.getName()).thenReturn("test@example.com");
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        Booking booking = Booking.builder().id(1L).user(user).build();
        when(bookingService.findBookingsForUser(user.getId())).thenReturn(List.of(booking));

        String view = controller.myBookings(authentication, model);

        assertEquals("booking/my-bookings", view);
        verify(model).addAttribute("bookings", List.of(booking));
    }

    @Test
    void testMyBookings_UserNotFound_RedirectsToLogin() {
        when(authentication.getName()).thenReturn("unknown@example.com");
        when(userService.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        String view = controller.myBookings(authentication, model);
        assertEquals("redirect:/login", view);
    }
}
