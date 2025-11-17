package com.example.hotelbooking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "rooms", uniqueConstraints = @UniqueConstraint(columnNames = { "hotel_id", "room_number" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // the hotel this room belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    @Column(name = "room_number", nullable = false)
    private String roomNumber; // e.g., "101"

    private String type; // e.g., "Deluxe", "Standard"

    private Integer capacity; // e.g., 2

    @Column(precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    private String description;
}
