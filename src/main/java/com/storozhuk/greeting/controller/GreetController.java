package com.storozhuk.greeting.controller;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetController {

    @GetMapping("/greet")
    public String greet(
        @RequestParam
        @NotBlank(message = "name must not be empty")
        String name) {
        return "Hello, " + name + "!";
    }
}
