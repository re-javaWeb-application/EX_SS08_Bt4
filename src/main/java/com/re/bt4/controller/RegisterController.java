package com.re.bt4.controller;

import com.re.bt4.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegisterController {

    @GetMapping("/")
    public String showHomeForm(@ModelAttribute("registerRequest") RegisterRequest registerRequest) {
        return "register-form";
    }

    @GetMapping("/register")
    public String showRegisterForm(@ModelAttribute("registerRequest") RegisterRequest registerRequest) {
        return "register-form";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "register-form";
        }

        return "register-success";
    }
}
