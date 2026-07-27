package com.example.springai2.controller;

import com.example.springai2.service.PromptTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step1PromptTemplateController {

    private final PromptTemplateService promptTemplateService;

    @GetMapping("/step1")
    public String form() {
        return "step1";
    }

    @PostMapping("/step1")
    public String submit(@RequestParam String mode,
                         @RequestParam(required = false) String topic,
                         @RequestParam(required = false) String adjective,
                         @RequestParam(required = false) String composer,
                         @RequestParam(required = false) String persona,
                         @RequestParam(required = false) String question,
                         Model model) {

        String answer = switch (mode) {
            case "template" -> promptTemplateService.byPromptTemplate(topic, adjective);
            case "client" -> promptTemplateService.byChatClientParam(composer);
            case "system" -> promptTemplateService.bySystemPromptTemplate(persona, question);
            default -> throw new IllegalArgumentException("알 수 없는 mode: " + mode);
        };

        model.addAttribute("mode", mode);
        model.addAttribute("topic", topic);
        model.addAttribute("adjective", adjective);
        model.addAttribute("composer", composer);
        model.addAttribute("persona", persona);
        model.addAttribute("question", question);
        model.addAttribute("answer", answer);
        return "step1";
    }

}
