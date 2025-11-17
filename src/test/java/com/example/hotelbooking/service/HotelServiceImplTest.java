package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;
import com.example.hotelbooking.service.impl.HotelServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HotelServiceImplTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private HotelServiceImpl hotelService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --- Hotel methods ---

    @Test
    void findAll_delegatesToRepository() {
        Hotel h1 = new Hotel();
        Hotel h2 = new Hotel();
        when(hotelRepository.findAll()).thenReturn(List.of(h1, h2));

        List<Hotel> result = hotelService.findAll();

        assertEquals(2, result.size());
        assertSame(h1, result.get(0));
        verify(hotelRepository).findAll();
    }

    @Test
    void findById_found_returnsOptional() {
        Hotel h = new Hotel();
        h.setId(5L);
        when(hotelRepository.findById(5L)).thenReturn(Optional.of(h));

        Optional<Hotel> opt = hotelService.findById(5L);

        assertTrue(opt.isPresent());
        assertEquals(5L, opt.get().getId());
        verify(hotelRepository).findById(5L);
    }

    @Test
    void findById_notFound_returnsEmptyOptional() {
        when(hotelRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Hotel> opt = hotelService.findById(99L);

        assertTrue(opt.isEmpty());
        verify(hotelRepository).findById(99L);
    }

    @Test
    void save_callsRepositoryAndReturnsSavedHotel() {
        Hotel h = new Hotel();
        h.setName("Nice Inn");
        when(hotelRepository.save(h)).thenReturn(h);

        Hotel saved = hotelService.save(h);

        assertSame(h, saved);
        assertEquals("Nice Inn", saved.getName());
        verify(hotelRepository).save(h);
    }

    @Test
    void deleteById_delegatesToRepository() {
        doNothing().when(hotelRepository).deleteById(7L);

        hotelService.deleteById(7L);

        verify(hotelRepository).deleteById(7L);
    }

    @Test
    void findByCity_delegatesToRepository() {
        Hotel h = new Hotel();
        h.setCity("Paris");
        when(hotelRepository.findByCityIgnoreCase("Paris")).thenReturn(List.of(h));

        List<Hotel> res = hotelService.findByCity("Paris");

        assertEquals(1, res.size());
        assertEquals("Paris", res.get(0).getCity());
        verify(hotelRepository).findByCityIgnoreCase("Paris");
    }

    // --- Room methods ---

    @Test
    void saveRoom_callsRepositoryAndReturnsSavedRoom() {
        Room r = new Room();
        r.setId(11L);
        when(roomRepository.save(r)).thenReturn(r);

        Room saved = hotelService.saveRoom(r);

        assertSame(r, saved);
        assertEquals(11L, saved.getId());
        verify(roomRepository).save(r);
    }

    @Test
    void deleteRoomById_delegatesToRepository() {
        doNothing().when(roomRepository).deleteById(3L);

        hotelService.deleteRoomById(3L);

        verify(roomRepository).deleteById(3L);
    }

    @Test
    void findRoomsByHotelId_returnsList() {
        Room r1 = new Room();
        r1.setId(21L);
        when(roomRepository.findByHotelId(2L)).thenReturn(List.of(r1));

        List<Room> rooms = hotelService.findRoomsByHotelId(2L);

        assertEquals(1, rooms.size());
        assertEquals(21L, rooms.get(0).getId());
        verify(roomRepository).findByHotelId(2L);
    }

    @Test
    void findRoomById_found_and_notFound() {
        Room r = new Room();
        r.setId(12L);
        when(roomRepository.findById(12L)).thenReturn(Optional.of(r));
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Room> found = hotelService.findRoomById(12L);
        Optional<Room> notFound = hotelService.findRoomById(99L);

        assertTrue(found.isPresent());
        assertEquals(12L, found.get().getId());
        assertTrue(notFound.isEmpty());

        verify(roomRepository).findById(12L);
        verify(roomRepository).findById(99L);
    }

    @Test
    void findAvailableRooms_delegatesToRepository_withDates() {
        Room r = new Room();
        r.setId(50L);
        LocalDate checkIn = LocalDate.of(2025, 12, 1);
        LocalDate checkOut = LocalDate.of(2025, 12, 5);

        when(roomRepository.findAvailableRoomsByHotelAndDateRange(8L, checkIn, checkOut))
                .thenReturn(List.of(r));

        List<Room> available = hotelService.findAvailableRooms(8L, checkIn, checkOut);

        assertEquals(1, available.size());
        assertEquals(50L, available.get(0).getId());
        verify(roomRepository).findAvailableRoomsByHotelAndDateRange(8L, checkIn, checkOut);
    }
}
