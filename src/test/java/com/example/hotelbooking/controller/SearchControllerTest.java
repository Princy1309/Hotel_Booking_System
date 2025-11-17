package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.service.HotelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.ui.Model;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class SearchControllerTest {

    @InjectMocks
    private SearchController controller;

    @Mock
    private HotelService hotelService;

    @Mock
    private Model model;

    private Hotel hotel;
    private Room room;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        hotel = Hotel.builder().id(1L).name("Test Hotel").city("City").build();
        room = Room.builder().id(1L).roomNumber("101").hotel(hotel).build();
    }

    @Test
    void testSearchForm_ReturnsSearchView() {
        String view = controller.searchForm();
        assertEquals("search/search", view);
    }

    @Test
    void testSearchResults_AddsAttributesAndReturnsResultsView() {
        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(2);

        when(hotelService.findByCity("City")).thenReturn(List.of(hotel));

        String view = controller.searchResults("City", checkIn, checkOut, model);

        assertEquals("search/results", view);
        verify(model).addAttribute("hotels", List.of(hotel));
        verify(model).addAttribute("checkIn", checkIn);
        verify(model).addAttribute("checkOut", checkOut);
        verify(model).addAttribute("city", "City");
    }

    @Test
    void testViewHotel_HotelNotFound_Redirects() {
        when(hotelService.findById(1L)).thenReturn(Optional.empty());

        String view = controller.viewHotel(1L, null, null, model);

        assertEquals("redirect:/search", view);
    }

    @Test
    void testViewHotel_WithDates_AddsAvailableRooms() {
        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(3);

        when(hotelService.findById(1L)).thenReturn(Optional.of(hotel));
        when(hotelService.findAvailableRooms(1L, checkIn, checkOut)).thenReturn(List.of(room));

        String view = controller.viewHotel(1L, checkIn, checkOut, model);

        assertEquals("hotel/view", view);
        verify(model).addAttribute("hotel", hotel);
        verify(model).addAttribute("checkIn", checkIn);
        verify(model).addAttribute("checkOut", checkOut);
        verify(model).addAttribute("rooms", List.of(room));
    }

    @Test
    void testViewHotel_WithoutDates_AddsAllRooms() {
        when(hotelService.findById(1L)).thenReturn(Optional.of(hotel));
        when(hotelService.findRoomsByHotelId(1L)).thenReturn(List.of(room));

        String view = controller.viewHotel(1L, null, null, model);

        assertEquals("hotel/view", view);
        verify(model).addAttribute("hotel", hotel);
        verify(model).addAttribute("checkIn", null);
        verify(model).addAttribute("checkOut", null);
        verify(model).addAttribute("rooms", List.of(room));
    }
}
