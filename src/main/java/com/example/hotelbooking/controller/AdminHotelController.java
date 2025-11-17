package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/hotels")
public class AdminHotelController {

    @Autowired
    private HotelService hotelService;

    @GetMapping
    public String listHotels(Model model) {
        model.addAttribute("hotels", hotelService.findAll());
        return "admin/hotels";
    }

    @GetMapping("/new")
    public String newHotelForm(Model model) {
        model.addAttribute("hotel", new Hotel());
        return "admin/hotel-form";
    }

    @PostMapping("/save")
    public String saveHotel(@Valid @ModelAttribute("hotel") Hotel hotel,
            BindingResult br, Model model) {
        if (br.hasErrors()) {
            return "admin/hotel-form";
        }
        hotelService.save(hotel);
        return "redirect:/admin/hotels";
    }

    @GetMapping("/edit/{id}")
    public String editHotel(@PathVariable Long id, Model model) {
        var opt = hotelService.findById(id);
        if (opt.isEmpty()) {
            return "redirect:/admin/hotels";
        }
        model.addAttribute("hotel", opt.get());
        return "admin/hotel-form";
    }

    @PostMapping("/delete/{id}")
    public String deleteHotel(@PathVariable Long id) {
        hotelService.deleteById(id);
        return "redirect:/admin/hotels";
    }
}
