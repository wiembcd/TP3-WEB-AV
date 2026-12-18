package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.AiAskRequest;
import com.novastack.promptpulse.dto.AiAskResponse;
import com.novastack.promptpulse.service.AiAssistantService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService aiService;

    public AiController(AiAssistantService aiService) {
        this.aiService = aiService;
    }
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String question,
                               @RequestParam String conversationId) {
        return aiService.stream(question, conversationId);
    }
    @PostMapping("/ask")
    public AiAskResponse ask(@RequestBody AiAskRequest request) {
        String answer = aiService.ask(request.question(), request.conversationId());
        return new AiAskResponse(request.conversationId(), answer);
    }
}