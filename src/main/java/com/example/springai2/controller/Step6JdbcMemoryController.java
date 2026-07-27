package com.example.springai2.controller;

import com.example.springai2.service.JdbcMemoryChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step6JdbcMemoryController {

    private final JdbcMemoryChatService jdbcMemoryChatService;

    @GetMapping("/step6")
    public String form(@RequestParam(defaultValue = "demo") String conversationId, Model model) {
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", jdbcMemoryChatService.history(conversationId));
        return "step6";
    }

    @PostMapping("/step6")
    public String ask(@RequestParam(defaultValue = "demo") String conversationId,
                      @RequestParam String message,
                      Model model) {
        model.addAttribute("answer", jdbcMemoryChatService.ask(conversationId, message));
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", jdbcMemoryChatService.history(conversationId));
        return "step6";
    }

}
