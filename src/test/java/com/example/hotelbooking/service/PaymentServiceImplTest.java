package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.BookingStatus;
import com.example.hotelbooking.entity.Payment;
import com.example.hotelbooking.entity.PaymentStatus;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.PaymentRepository;
import com.example.hotelbooking.service.impl.PaymentServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void simulatePayment_bookingNotFound_throws() {
        Long bookingId = 99L;
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> paymentService.simulatePayment(bookingId));
        assertTrue(ex.getMessage().toLowerCase().contains("booking not found"));

        verify(bookingRepository).findById(bookingId);
        verifyNoMoreInteractions(bookingRepository);
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void simulatePayment_existingPayment_returnIt_andDoNotSaveNew() {
        Long bookingId = 10L;

        Booking bookingMock = mock(Booking.class);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(bookingMock));

        Payment existing = Payment.builder()
                .booking(bookingMock)
                .amount(new BigDecimal("150"))
                .transactionId("SIM-EXIST")
                .status(PaymentStatus.SUCCESS)
                .createdAt(LocalDateTime.now())
                .build();

        when(paymentRepository.findByBookingId(bookingId)).thenReturn(Optional.of(existing));

        Payment result = paymentService.simulatePayment(bookingId);

        assertSame(existing, result);

        // bookingRepository.save should NOT be invoked because existing payment was
        // found
        verify(bookingRepository).findById(bookingId);
        verify(paymentRepository).findByBookingId(bookingId);

        verify(bookingRepository, never()).save(any());
        verify(paymentRepository, never()).save(argThat(p -> p != existing));
    }

    @Test
    void simulatePayment_noExisting_createsBookingConfirmed_andSavesPayment() {
        Long bookingId = 20L;

        // prepare booking mock with totalAmount
        Booking bookingMock = mock(Booking.class);
        when(bookingRepository.findById(bookingId)).thenReturn(Optional.of(bookingMock));
        when(bookingMock.getTotalAmount()).thenReturn(new BigDecimal("299.99"));

        // simulate no existing payment
        when(paymentRepository.findByBookingId(bookingId)).thenReturn(Optional.empty());

        // paymentRepository.save should return the payment that was passed in
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));

        Payment result = paymentService.simulatePayment(bookingId);

        // result should reflect the booking total and successful status
        assertNotNull(result);
        assertEquals(new BigDecimal("299.99"), result.getAmount());
        assertEquals(PaymentStatus.SUCCESS, result.getStatus());
        assertNotNull(result.getTransactionId());
        assertTrue(result.getTransactionId().startsWith("SIM-"));

        // booking status was set to CONFIRMED and saved
        verify(bookingRepository).findById(bookingId);
        verify(paymentRepository).findByBookingId(bookingId);

        // verify booking.setStatus(BookingStatus.CONFIRMED) was called
        verify(bookingMock).setStatus(BookingStatus.CONFIRMED);

        // verify bookingRepository.save was called with bookingMock
        verify(bookingRepository).save(bookingMock);

        // verify paymentRepository.save was called and returned the result
        verify(paymentRepository).save(any(Payment.class));
    }
}
