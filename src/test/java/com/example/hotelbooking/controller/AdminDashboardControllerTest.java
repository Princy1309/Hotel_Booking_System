package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.*;
import com.example.hotelbooking.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminDashboardControllerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private HotelRepository hotelRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private AdminDashboardController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void dashboard_populatesCountsAndRevenue_andReturnsView() {
        when(userRepository.count()).thenReturn(5L);
        when(hotelRepository.count()).thenReturn(2L);
        when(bookingRepository.count()).thenReturn(7L);
        when(paymentRepository.count()).thenReturn(3L);

        Payment p1 = Payment.builder().amount(new BigDecimal("100.00")).status(PaymentStatus.SUCCESS)
                .createdAt(LocalDateTime.now()).build();
        Payment p2 = Payment.builder().amount(new BigDecimal("50.50")).status(PaymentStatus.FAILED)
                .createdAt(LocalDateTime.now()).build();
        Payment p3 = Payment.builder().amount(new BigDecimal("25.00")).status(PaymentStatus.SUCCESS)
                .createdAt(LocalDateTime.now()).build();

        when(paymentRepository.findAll()).thenReturn(List.of(p1, p2, p3));

        Model model = new ExtendedModelMap();
        String view = controller.dashboard(model);

        assertEquals("admin/dashboard", view);
        assertEquals(5L, model.getAttribute("users"));
        assertEquals(2L, model.getAttribute("hotels"));
        assertEquals(7L, model.getAttribute("bookings"));
        assertEquals(3L, model.getAttribute("payments"));

        // revenue = 100.00 + 25.00 = 125.00 -> as double
        Object revObj = model.getAttribute("revenue");
        assertTrue(revObj instanceof Double);
        double rev = (Double) revObj;
        assertEquals(125.00, rev, 0.0001);

        verify(userRepository).count();
        verify(hotelRepository).count();
        verify(bookingRepository).count();
        verify(paymentRepository).count();
        verify(paymentRepository).findAll();
    }

    @Test
    void deactivateUser_cannotDeactivateSelf_setsErrorAndRedirects() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin@example.com");

        User admin = new User();
        admin.setId(10L);
        admin.setEmail("admin@example.com");

        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));

        Model model = new ExtendedModelMap();
        String res = controller.deactivateUser(10L, auth, model);

        assertEquals("redirect:/admin/users", res);
        assertEquals("You cannot deactivate your own account.", model.getAttribute("error"));
        verify(userRepository).findByEmail("admin@example.com");
        verify(userRepository, never()).save(any());
    }

    @Test
    void deactivateUser_deactivatesOtherUser_andRedirects() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("admin@example.com");

        User admin = new User();
        admin.setId(1L);
        admin.setEmail("admin@example.com");
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));

        User target = new User();
        target.setId(2L);
        target.setEnabled(true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(target));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        Model model = new ExtendedModelMap();
        String res = controller.deactivateUser(2L, auth, model);

        assertEquals("redirect:/admin/users", res);
        assertFalse(target.isEnabled());
        verify(userRepository).findById(2L);
        verify(userRepository).save(target);
    }

    @Test
    void activateUser_activatesIfPresent_andRedirects() {
        User u = new User();
        u.setId(3L);
        u.setEnabled(false);

        when(userRepository.findById(3L)).thenReturn(Optional.of(u));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        String res = controller.activateUser(3L);

        assertEquals("redirect:/admin/users", res);
        assertTrue(u.isEnabled());
        verify(userRepository).findById(3L);
        verify(userRepository).save(u);
    }

    @Test
    void adminCancelBooking_present_setsCancelledAndSaves() {
        Booking b = new Booking();
        b.setId(10L);
        b.setStatus(BookingStatus.PENDING);
        when(bookingRepository.findById(10L)).thenReturn(Optional.of(b));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));

        String res = controller.adminCancelBooking(10L);

        assertEquals("redirect:/admin/bookings", res);
        assertEquals(BookingStatus.CANCELLED, b.getStatus());
        verify(bookingRepository).findById(10L);
        verify(bookingRepository).save(b);
    }

    @Test
    void adminCancelBooking_notPresent_redirectsWithoutSaving() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        String res = controller.adminCancelBooking(99L);

        assertEquals("redirect:/admin/bookings", res);
        verify(bookingRepository).findById(99L);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void listPayments_sortsByCreatedAtDesc_andReturnsView() {
        Payment p1 = Payment.builder().id(1L).createdAt(LocalDateTime.of(2025, 1, 1, 10, 0)).build();
        Payment p2 = Payment.builder().id(2L).createdAt(LocalDateTime.of(2025, 2, 1, 10, 0)).build();
        Payment p3 = Payment.builder().id(3L).createdAt(LocalDateTime.of(2024, 12, 1, 10, 0)).build();

        when(paymentRepository.findAll()).thenReturn(List.of(p1, p2, p3));

        Model model = new ExtendedModelMap();
        String view = controller.listPayments(model);

        assertEquals("admin/payments", view);
        @SuppressWarnings("unchecked")
        List<Payment> payments = (List<Payment>) model.getAttribute("payments");
        assertEquals(3, payments.size());
        // p2 (Feb) first, then p1 (Jan), then p3 (Dec prev year)
        assertEquals(2L, payments.get(0).getId());
        assertEquals(1L, payments.get(1).getId());
        assertEquals(3L, payments.get(2).getId());

        verify(paymentRepository).findAll();
    }

    @Test
    void viewPayment_present_returnsViewWithPayment() {
        Payment p = Payment.builder().id(7L).createdAt(LocalDateTime.now()).amount(new BigDecimal("10"))
                .status(PaymentStatus.SUCCESS).build();
        when(paymentRepository.findById(7L)).thenReturn(Optional.of(p));

        Model model = new ExtendedModelMap();
        String view = controller.viewPayment(7L, model);

        assertEquals("admin/payment-view", view);
        assertSame(p, model.getAttribute("payment"));
        verify(paymentRepository).findById(7L);
    }

    @Test
    void viewPayment_absent_redirectsToPayments() {
        when(paymentRepository.findById(8L)).thenReturn(Optional.empty());

        Model model = new ExtendedModelMap();
        String view = controller.viewPayment(8L, model);

        assertEquals("redirect:/admin/payments", view);
        verify(paymentRepository).findById(8L);
    }

    @Test
    void hotels_redirectsToAdminHotels() {
        assertEquals("redirect:/admin/hotels", controller.hotels());
    }
}
