package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.*;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.service.impl.BookingServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- createBooking invalid input cases ----------

    @Test
    void createBooking_nullDates_throws() {
        User user = new User();
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(user, 1L, null, LocalDate.now().plusDays(1)));
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(user, 1L, LocalDate.now(), null));
    }

    @Test
    void createBooking_checkOutNotAfter_throws() {
        User user = new User();
        LocalDate checkIn = LocalDate.of(2025, 12, 5);
        LocalDate checkOut = LocalDate.of(2025, 12, 5); // same day -> not after
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(user, 1L, checkIn, checkOut));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid check-in"));
    }

    @Test
    void createBooking_roomNotFound_throws() {
        User user = new User();
        when(roomRepository.findById(7L)).thenReturn(Optional.empty());

        LocalDate in = LocalDate.of(2025, 12, 1);
        LocalDate out = LocalDate.of(2025, 12, 3);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(user, 7L, in, out));
        assertTrue(ex.getMessage().toLowerCase().contains("room not found"));

        verify(roomRepository).findById(7L);
        verifyNoInteractions(bookingRepository);
    }

    @Test
    void createBooking_overlappingBookings_throws() {
        User user = new User();
        Room room = new Room();
        room.setId(4L);

        when(roomRepository.findById(4L)).thenReturn(Optional.of(room));
        when(bookingRepository.countOverlappingBookings(eq(4L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(2L);

        LocalDate in = LocalDate.of(2025, 10, 1);
        LocalDate out = LocalDate.of(2025, 10, 4);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(user, 4L, in, out));
        assertTrue(ex.getMessage().toLowerCase().contains("not available"));

        verify(roomRepository).findById(4L);
        verify(bookingRepository).countOverlappingBookings(eq(4L), eq(in), eq(out));
    }

    // ---------- createBooking success ----------

    @Test
    void createBooking_success_calculatesTotalAndSaves() {
        User user = new User();
        user.setId(99L);

        Room room = new Room();
        room.setId(8L);
        room.setPricePerNight(new BigDecimal("100.00"));

        when(roomRepository.findById(8L)).thenReturn(Optional.of(room));
        when(bookingRepository.countOverlappingBookings(eq(8L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(0L);

        // repository.save should return the same booking instance passed
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));

        LocalDate in = LocalDate.of(2025, 12, 1);
        LocalDate out = LocalDate.of(2025, 12, 4); // 3 nights

        Booking saved = bookingService.createBooking(user, 8L, in, out);

        assertNotNull(saved);
        assertEquals(user, saved.getUser());
        assertEquals(room, saved.getRoom());
        assertEquals(BookingStatus.PENDING, saved.getStatus());
        assertEquals(new BigDecimal("300.00"), saved.getTotalAmount());
        assertEquals(in, saved.getCheckIn());
        assertEquals(out, saved.getCheckOut());

        verify(roomRepository).findById(8L);
        verify(bookingRepository).countOverlappingBookings(eq(8L), eq(in), eq(out));
        verify(bookingRepository).save(any(Booking.class));
    }

    // ---------- findById and findBookingsForUser delegation ----------

    @Test
    void findById_delegatesToRepository() {
        Booking b = new Booking();
        b.setId(5L);
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(b));

        Optional<Booking> res = bookingService.findById(5L);
        assertTrue(res.isPresent());
        assertEquals(5L, res.get().getId());
        verify(bookingRepository).findById(5L);
    }

    @Test
    void findBookingsForUser_delegatesToRepository() {
        Booking b1 = new Booking();
        Booking b2 = new Booking();
        when(bookingRepository.findByUserIdOrderByCreatedAtDesc(42L)).thenReturn(List.of(b1, b2));

        List<Booking> res = bookingService.findBookingsForUser(42L);
        assertEquals(2, res.size());
        verify(bookingRepository).findByUserIdOrderByCreatedAtDesc(42L);
    }

    // ---------- cancelBooking paths ----------

    @Test
    void cancelBooking_notFound_throws() {
        when(bookingRepository.findById(100L)).thenReturn(Optional.empty());

        User u = new User();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(100L, u));
        assertTrue(ex.getMessage().toLowerCase().contains("booking not found"));

        verify(bookingRepository).findById(100L);
    }

    @Test
    void cancelBooking_wrongUser_throws() {
        User owner = new User();
        owner.setId(1L);
        User requester = new User();
        requester.setId(2L);

        Booking booking = new Booking();
        booking.setId(200L);
        booking.setUser(owner);
        booking.setStatus(BookingStatus.PENDING);

        when(bookingRepository.findById(200L)).thenReturn(Optional.of(booking));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(200L, requester));
        assertTrue(ex.getMessage().toLowerCase().contains("not allowed"));

        verify(bookingRepository).findById(200L);
    }

    @Test
    void cancelBooking_alreadyCancelled_throws() {
        User owner = new User();
        owner.setId(5L);
        Booking booking = new Booking();
        booking.setId(300L);
        booking.setUser(owner);
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findById(300L)).thenReturn(Optional.of(booking));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(300L, owner));
        assertTrue(ex.getMessage().toLowerCase().contains("already cancelled"));

        verify(bookingRepository).findById(300L);
    }

    @Test
    void cancelBooking_success_setsStatusCancelled_andSaves() {
        User owner = new User();
        owner.setId(7L);
        Booking booking = new Booking();
        booking.setId(400L);
        booking.setUser(owner);
        booking.setStatus(BookingStatus.PENDING);

        when(bookingRepository.findById(400L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));

        Booking res = bookingService.cancelBooking(400L, owner);

        assertNotNull(res);
        assertEquals(BookingStatus.CANCELLED, res.getStatus());
        verify(bookingRepository).findById(400L);
        verify(bookingRepository).save(booking);
    }
}
