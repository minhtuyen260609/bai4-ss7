package org.example.bai4ss7.controller;

import java.io.IOException;
import java.util.Optional;

import org.example.bai4ss7.dto.FoodForm;
import org.example.bai4ss7.model.Food;
import org.example.bai4ss7.service.FoodService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/foods")
public class FoodController {
    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping("/form")
    public String showForm(Model model) {
        if (!model.containsAttribute("foodForm")) {
            model.addAttribute("foodForm", new FoodForm());
        }
        return "food-form";
    }

    @PostMapping
    public String saveFood(@ModelAttribute("foodForm") FoodForm foodForm,
                           RedirectAttributes redirectAttributes) {
        try {
            Food savedFood = foodService.save(foodForm);
            redirectAttributes.addFlashAttribute("message", "Luu mon an thanh cong.");
            return "redirect:/foods/detail?id=" + savedFood.getId();
        } catch (IllegalArgumentException | IOException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            redirectAttributes.addFlashAttribute("foodForm", copyForm(foodForm));
            return "redirect:/foods/form";
        }
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") Long id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        Optional<Food> food = foodService.findById(id);
        if (!food.isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Khong tim thay mon an.");
            return "redirect:/foods/form";
        }

        model.addAttribute("food", food.get());
        return "food-detail";
    }

    private FoodForm copyForm(FoodForm source) {
        FoodForm copied = new FoodForm();
        copied.setName(source.getName());
        copied.setDescription(source.getDescription());
        copied.setPrice(source.getPrice());
        return copied;
    }
}
