package com.example.springai2.controller;

import com.example.springai2.service.MemoryChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step5MemoryController {

    private final MemoryChatService memoryChatService;

    @GetMapping("/step5")
    public String form(@RequestParam(defaultValue = "demo") String conversationId, Model model) {
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", memoryChatService.history(conversationId));
        return "step5";
    }

    @PostMapping("/step5")
    public String ask(@RequestParam(defaultValue = "demo") String conversationId,
                      @RequestParam String message,
                      Model model) {
        model.addAttribute("answer", memoryChatService.ask(conversationId, message));
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", memoryChatService.history(conversationId));
        return "step5";
    }

}
