package com.example.springai2.controller;

import com.example.springai2.service.AdvisorChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step4AdvisorController {

    private final AdvisorChatService advisorChatService;

    @GetMapping("/step4")
    public String form() {
        return "step4";
    }

    @PostMapping("/step4")
    public String submit(@RequestParam String question, Model model) {
        model.addAttribute("question", question);
        model.addAttribute("answer", advisorChatService.ask(question));
        return "step4";
    }

}
