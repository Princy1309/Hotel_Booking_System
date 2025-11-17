package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.service.HotelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AdminHotelControllerTest {

    @InjectMocks
    private AdminHotelController controller;

    @Mock
    private HotelService hotelService;

    @Mock
    private Model model;

    @Mock
    private BindingResult bindingResult;

    private Hotel hotel;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        hotel = Hotel.builder().id(1L).name("Test Hotel").city("City").build();
    }

    @Test
    void testListHotels_ReturnsHotelsView() {
        when(hotelService.findAll()).thenReturn(List.of(hotel));

        String view = controller.listHotels(model);

        assertEquals("admin/hotels", view);
        verify(model).addAttribute("hotels", List.of(hotel));
    }

    @Test
    void testNewHotelForm_ReturnsFormView() {
        String view = controller.newHotelForm(model);

        assertEquals("admin/hotel-form", view);
        verify(model).addAttribute(eq("hotel"), any(Hotel.class));
    }

    @Test
    void testSaveHotel_NoErrors_SavesAndRedirects() {
        when(bindingResult.hasErrors()).thenReturn(false);

        String view = controller.saveHotel(hotel, bindingResult, model);

        assertEquals("redirect:/admin/hotels", view);
        verify(hotelService).save(hotel);
    }

    @Test
    void testSaveHotel_HasErrors_ReturnsForm() {
        when(bindingResult.hasErrors()).thenReturn(true);

        String view = controller.saveHotel(hotel, bindingResult, model);

        assertEquals("admin/hotel-form", view);
        verify(hotelService, never()).save(hotel);
    }

    @Test
    void testEditHotel_Found_ReturnsForm() {
        when(hotelService.findById(1L)).thenReturn(Optional.of(hotel));

        String view = controller.editHotel(1L, model);

        assertEquals("admin/hotel-form", view);
        verify(model).addAttribute("hotel", hotel);
    }

    @Test
    void testEditHotel_NotFound_Redirects() {
        when(hotelService.findById(1L)).thenReturn(Optional.empty());

        String view = controller.editHotel(1L, model);

        assertEquals("redirect:/admin/hotels", view);
        verify(model, never()).addAttribute(eq("hotel"), any());
    }

    @Test
    void testDeleteHotel_CallsServiceAndRedirects() {
        String view = controller.deleteHotel(1L);

        assertEquals("redirect:/admin/hotels", view);
        verify(hotelService).deleteById(1L);
    }
}
