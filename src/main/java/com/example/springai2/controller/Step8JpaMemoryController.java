package com.example.springai2.controller;

import com.example.springai2.service.JpaMemoryChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step8JpaMemoryController {

    private final JpaMemoryChatService jpaMemoryChatService;

    @GetMapping("/step8")
    public String form(@RequestParam(defaultValue = "demo") String conversationId, Model model) {
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", jpaMemoryChatService.history(conversationId));
        return "step8";
    }

    @PostMapping("/step8")
    public String ask(@RequestParam(defaultValue = "demo") String conversationId,
                      @RequestParam String message,
                      Model model) {
        model.addAttribute("answer", jpaMemoryChatService.ask(conversationId, message));
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", jpaMemoryChatService.history(conversationId));
        return "step8";
    }

}
