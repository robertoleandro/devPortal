package com.avazzy.devPortal.controller;

import com.avazzy.devPortal.service.ApiRegistryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;

@Controller // Note que usamos @Controller, não @RestController
@RequestMapping("/dashboard")
public class ApiViewController {

    private final ApiRegistryService service;

    public ApiViewController(ApiRegistryService service) {
        this.service = service;
    }

    @GetMapping
    public String showDashboard(Model model) {
        model.addAttribute("apis", service.findAll());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("threshold", LocalDate.now().plusDays(7));
        return "dashboard"; // Isso vai procurar por src/main/resources/templates/dashboard.html
    }
}

