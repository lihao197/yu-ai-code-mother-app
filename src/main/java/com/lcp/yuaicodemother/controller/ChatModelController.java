package com.lcp.yuaicodemother.controller;

import com.lcp.yuaicodemother.ai.AiCodeMotherService;
import dev.langchain4j.model.chat.ChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ChatModelController {

    @Resource
    private ChatModel chatModel;

    @Resource
    private AiCodeMotherService aiCodeMotherService;

    public ChatModelController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/model")
    public String model(@RequestParam(value = "message", defaultValue = "Hello") String message) {
        return null;
    }


}