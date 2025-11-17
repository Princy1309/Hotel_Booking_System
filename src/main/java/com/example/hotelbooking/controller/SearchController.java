package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
public class SearchController {

    @Autowired
    private HotelService hotelService;

    @GetMapping("/search")
    public String searchForm() {
        return "search/search";
    }

    @GetMapping("/search/results")
    public String searchResults(@RequestParam String city,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            Model model) {
        List<Hotel> hotels = hotelService.findByCity(city);
        model.addAttribute("hotels", hotels);
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);
        model.addAttribute("city", city);
        return "search/results";
    }

    @GetMapping("/hotel/{id}/view")
    public String viewHotel(@PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            Model model) {
        var opt = hotelService.findById(id);
        if (opt.isEmpty())
            return "redirect:/search";

        Hotel hotel = opt.get();
        model.addAttribute("hotel", hotel);
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);

        if (checkIn != null && checkOut != null) {
            var availableRooms = hotelService.findAvailableRooms(id, checkIn, checkOut);
            model.addAttribute("rooms", availableRooms);
        } else {
            model.addAttribute("rooms", hotelService.findRoomsByHotelId(id));
        }

        return "hotel/view";
    }
}
