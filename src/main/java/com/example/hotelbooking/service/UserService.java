package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.User;

import java.util.Optional;

public interface UserService {
    Optional<User> findByEmail(String email);

    User save(User user);
}
