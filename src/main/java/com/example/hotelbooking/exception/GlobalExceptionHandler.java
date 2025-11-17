package com.example.hotelbooking.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ---------- HTML pages (for browser requests) ----------
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, HttpServletRequest req, Model model) {
        log.warn("Resource not found: {} at {}", ex.getMessage(), req.getRequestURI());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", HttpStatus.NOT_FOUND.value());
        model.addAttribute("error", "Not Found");
        model.addAttribute("message", ex.getMessage() == null ? "Requested resource not found" : ex.getMessage());
        model.addAttribute("path", req.getRequestURI());
        return "error/404";
    }

    @ExceptionHandler(BadRequestException.class)
    public String handleBadRequest(BadRequestException ex, HttpServletRequest req, Model model) {
        log.warn("Bad request: {} at {}", ex.getMessage(), req.getRequestURI());
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("error", "Bad Request");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("path", req.getRequestURI());
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneral(Exception ex, HttpServletRequest req, Model model) {
        log.error("Unhandled exception at " + req.getRequestURI(), ex);
        model.addAttribute("timestamp", LocalDateTime.now());
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("error", "Internal Server Error");
        model.addAttribute("message", "Something went wrong. Try again later.");
        model.addAttribute("path", req.getRequestURI());
        return "error/error";
    }

    @ExceptionHandler(Throwable.class)
    @ResponseBody
    public ResponseEntity<Object> handleAnyThrowable(Throwable ex, HttpServletRequest req) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", "Internal Server Error");
        body.put("message", "Unexpected error");
        body.put("path", req.getRequestURI());
        log.error("Unexpected error at " + req.getRequestURI(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
