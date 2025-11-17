package com.example.hotelbooking.controller;

import com.example.hotelbooking.entity.Role;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private UserService userService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void login_returnsLoginView() {
        String v = controller.login();
        assertEquals("login", v);
    }

    @Test
    void home_returnsIndexView() {
        assertEquals("index", controller.home());
    }

    @Test
    void registerForm_putsEmptyUserInModel_andReturnsRegisterView() {
        Model model = new ExtendedModelMap();
        String view = controller.registerForm(model);

        assertEquals("register", view);
        assertTrue(model.containsAttribute("user"));
        Object u = model.getAttribute("user");
        assertNotNull(u);
        assertTrue(u instanceof User);
    }

    @Test
    void registerSubmit_whenBindingHasErrors_returnsRegisterAndDoesNotCallService() {
        User user = new User();
        user.setEmail("a@x.com");
        user.setPassword("pw");

        BindingResult br = mock(BindingResult.class);
        when(br.hasErrors()).thenReturn(true);

        Model model = new ExtendedModelMap();
        String view = controller.registerSubmit(user, br, model);

        assertEquals("register", view);
        verifyNoInteractions(userService);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerSubmit_whenEmailExists_setsErrorAndReturnsRegister() {
        User user = new User();
        user.setEmail("exists@x.com");
        user.setPassword("pw");

        BindingResult br = mock(BindingResult.class);
        when(br.hasErrors()).thenReturn(false);

        when(userService.findByEmail("exists@x.com")).thenReturn(Optional.of(new User()));

        ExtendedModelMap model = new ExtendedModelMap();
        String view = controller.registerSubmit(user, br, model);

        assertEquals("register", view);
        assertTrue(model.containsAttribute("error"));
        assertEquals("Email already exists", model.getAttribute("error"));
        verify(userService).findByEmail("exists@x.com");
        verify(userService, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registerSubmit_success_encodesPassword_setsRole_andSavesAndRedirects() {
        User user = new User();
        user.setEmail("new@x.com");
        user.setPassword("rawpass");

        BindingResult br = mock(BindingResult.class);
        when(br.hasErrors()).thenReturn(false);

        when(userService.findByEmail("new@x.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("rawpass")).thenReturn("ENCODED");

        ExtendedModelMap model = new ExtendedModelMap();
        String view = controller.registerSubmit(user, br, model);

        // redirect on success
        assertEquals("redirect:/login?registered", view);

        // password must be encoded and set on the same user instance
        assertEquals("ENCODED", user.getPassword());

        // role set to ROLE_USER
        Set<Role> roles = user.getRoles();
        assertNotNull(roles);
        assertTrue(roles.contains(Role.ROLE_USER));

        // saved once
        verify(userService).findByEmail("new@x.com");
        verify(passwordEncoder).encode("rawpass");
        verify(userService).save(user);
    }
}
