package com.example.springai2.controller;

import com.example.springai2.service.MyBatisMemoryChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class Step7MyBatisMemoryController {

    private final MyBatisMemoryChatService myBatisMemoryChatService;

    @GetMapping("/step7")
    public String form(@RequestParam(defaultValue = "demo") String conversationId, Model model) {
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", myBatisMemoryChatService.history(conversationId));
        return "step7";
    }

    @PostMapping("/step7")
    public String ask(@RequestParam(defaultValue = "demo") String conversationId,
                      @RequestParam String message,
                      Model model) {
        model.addAttribute("answer", myBatisMemoryChatService.ask(conversationId, message));
        model.addAttribute("conversationId", conversationId);
        model.addAttribute("history", myBatisMemoryChatService.history(conversationId));
        return "step7";
    }

}
