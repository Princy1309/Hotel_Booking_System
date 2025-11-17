package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/rooms")
public class AdminRoomController {

    @Autowired
    private HotelService hotelService;

    @GetMapping("/hotel/{hotelId}")
    public String listRooms(@PathVariable Long hotelId, Model model) {
        Hotel hotel = hotelService.findById(hotelId).orElse(null);
        if (hotel == null)
            return "redirect:/admin/hotels";
        model.addAttribute("hotel", hotel);
        model.addAttribute("rooms", hotelService.findRoomsByHotelId(hotelId));
        return "admin/rooms";
    }

    @GetMapping("/hotel/{hotelId}/new")
    public String newRoomForm(@PathVariable Long hotelId, Model model) {
        var hotel = hotelService.findById(hotelId).orElse(null);
        if (hotel == null)
            return "redirect:/admin/hotels";
        Room room = new Room();
        room.setHotel(hotel);
        model.addAttribute("room", room);
        model.addAttribute("hotel", hotel);
        return "admin/room-form";
    }

    @PostMapping("/save")
    public String saveRoom(@Valid @ModelAttribute("room") Room room, BindingResult br, Model model) {
        // If validation errors, re-render form with hotel info
        if (br.hasErrors()) {
            // ensure hotel attribute for the form exists (avoid NPE)
            if (room.getHotel() != null) {
                model.addAttribute("hotel", room.getHotel());
            }
            return "admin/room-form";
        }

        // Defensive: ensure hotel is a managed entity before saving the room
        Long hotelId = (room.getHotel() != null) ? room.getHotel().getId() : null;
        if (hotelId == null) {
            // no hotel id -> redirect back to hotels list (could show message)
            return "redirect:/admin/hotels";
        }

        Hotel hotel = hotelService.findById(hotelId).orElse(null);
        if (hotel == null) {
            return "redirect:/admin/hotels";
        }

        // attach managed hotel instance
        room.setHotel(hotel);

        hotelService.saveRoom(room);

        return "redirect:/admin/rooms/hotel/" + hotel.getId();
    }

    @PostMapping("/delete/{id}")
    public String deleteRoom(@PathVariable Long id) {
        var opt = hotelService.findRoomById(id);
        if (opt.isPresent()) {
            Long hotelId = opt.get().getHotel().getId();
            hotelService.deleteRoomById(id);
            return "redirect:/admin/rooms/hotel/" + hotelId;
        }
        return "redirect:/admin/hotels";
    }
}
