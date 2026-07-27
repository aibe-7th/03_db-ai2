package com.example.springai2.controller;

import com.example.springai2.service.StructuredOutputService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step2StructuredController {

    private final StructuredOutputService structuredOutputService;

    @GetMapping("/step2")
    public String form() {
        return "step2";
    }

    @PostMapping("/step2")
    public String submit(@RequestParam String mode,
                         @RequestParam String keyword,
                         Model model) {

        switch (mode) {
            case "entity" -> model.addAttribute("movie", structuredOutputService.recommend(keyword));
            case "list" -> model.addAttribute("titles", structuredOutputService.recommendTitles(keyword));
            case "map" -> model.addAttribute("attributes", structuredOutputService.recommendAsMap(keyword));
            default -> throw new IllegalArgumentException("알 수 없는 mode: " + mode);
        }

        model.addAttribute("mode", mode);
        model.addAttribute("keyword", keyword);
        return "step2";
    }

}
