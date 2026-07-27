package com.example.springai2.controller;

import com.example.springai2.dto.ConversionResult;
import com.example.springai2.service.ConverterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step3ConverterController {

    private final ConverterService converterService;

    @GetMapping("/step3")
    public String form() {
        return "step3";
    }

    @PostMapping("/step3")
    public String submit(@RequestParam String keyword, Model model) {
        ConversionResult result = converterService.convert(keyword);

        model.addAttribute("keyword", keyword);
        model.addAttribute("result", result);
        return "step3";
    }

}
