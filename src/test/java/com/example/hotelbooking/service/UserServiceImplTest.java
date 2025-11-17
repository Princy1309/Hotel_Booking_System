package com.example.hotelbooking.service;

import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.UserRepository;
import com.example.hotelbooking.service.impl.UserServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findByEmail_returnsUser_whenPresent() {
        User user = new User();
        user.setEmail("test@gmail.com");

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByEmail("test@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("test@gmail.com", result.get().getEmail());
        verify(userRepository, times(1)).findByEmail("test@gmail.com");
    }

    @Test
    void findByEmail_returnsEmpty_whenNotFound() {
        when(userRepository.findByEmail("unknown@gmail.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.findByEmail("unknown@gmail.com");

        assertFalse(result.isPresent());
        verify(userRepository, times(1)).findByEmail("unknown@gmail.com");
    }

    @Test
    void save_callsRepository_andReturnsSavedUser() {
        User user = new User();
        user.setEmail("save@gmail.com");

        when(userRepository.save(user)).thenReturn(user);

        User result = userService.save(user);

        assertEquals("save@gmail.com", result.getEmail());
        verify(userRepository, times(1)).save(user);
    }
}
