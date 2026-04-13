package org.example.bai4ss7.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String redirectToForm() {
        return "redirect:/foods/form";
    }
}
