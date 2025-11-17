package com.example.hotelbooking.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GlobalExceptionHandler (hotelbooking).
 */
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler handler;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(request.getRequestURI()).thenReturn("/test/path");
    }

    @Test
    void handleNotFound_returns404View_andSetsDefaultMessageWhenNull() {
        // create exception with null message to trigger default message branch
        ResourceNotFoundException ex = new ResourceNotFoundException((String) null);

        Model model = new ExtendedModelMap();
        String view = handler.handleNotFound(ex, request, model);

        assertEquals("error/404", view);
        assertEquals(404, model.getAttribute("status"));
        assertEquals("Not Found", model.getAttribute("error"));
        assertEquals("Requested resource not found", model.getAttribute("message"));
        assertEquals("/test/path", model.getAttribute("path"));
        assertNotNull(model.getAttribute("timestamp"));
    }

    @Test
    void handleNotFound_withMessage_usesProvidedMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Hotel not found");

        Model model = new ExtendedModelMap();
        String view = handler.handleNotFound(ex, request, model);

        assertEquals("error/404", view);
        assertEquals("Hotel not found", model.getAttribute("message"));
    }

    @Test
    void handleBadRequest_returnsErrorView_andSetsMessage() {
        BadRequestException ex = new BadRequestException("Invalid input");

        Model model = new ExtendedModelMap();
        String view = handler.handleBadRequest(ex, request, model);

        assertEquals("error/error", view);
        assertEquals(400, model.getAttribute("status"));
        assertEquals("Bad Request", model.getAttribute("error"));
        assertEquals("Invalid input", model.getAttribute("message"));
        assertEquals("/test/path", model.getAttribute("path"));
    }

    @Test
    void handleGeneral_returnsInternalErrorView_andGenericMessage() {
        Exception ex = new RuntimeException("boom");

        Model model = new ExtendedModelMap();
        String view = handler.handleGeneral(ex, request, model);

        assertEquals("error/error", view);
        assertEquals(500, model.getAttribute("status"));
        assertEquals("Internal Server Error", model.getAttribute("error"));
        assertEquals("Something went wrong. Try again later.", model.getAttribute("message"));
        assertEquals("/test/path", model.getAttribute("path"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void handleAnyThrowable_returns500JsonBody_withUnexpectedMessage() {
        Throwable t = new Throwable("tboom");

        ResponseEntity<Object> resp = handler.handleAnyThrowable(t, request);

        assertEquals(500, resp.getStatusCode().value());
        Map<String, Object> body = (Map<String, Object>) resp.getBody();
        assertEquals(500, body.get("status"));
        assertEquals("Internal Server Error", body.get("error"));
        assertEquals("Unexpected error", body.get("message"));
    }

}
