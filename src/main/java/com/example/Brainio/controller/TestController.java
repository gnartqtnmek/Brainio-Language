package com.example.Brainio.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    
    @GetMapping("/api/test")
    public String apiTest() {
        return "API Test working!";
    }
    
    @GetMapping("/api/simple")
    public String simple() {
        return "Simple API working!";
    }
    
    @GetMapping("/test")
    public String test() {
        return "Test endpoint working!";
    }
} 