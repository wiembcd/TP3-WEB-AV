package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private final ChatClient chatClient;

    public AiAssistantService(ChatClient.Builder builder,
                              SessionService sessionService,
                              ToolCallbackProvider toolCallbackProvider) {
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant PromptPulse. Pour toute question sur la consommation de tokens,
                        le quota ou l'usage d'un ingénieur, appelle TOUJOURS l'outil getMonthlyUsage
                        avec le nom complet de l'ingénieur. N'invente jamais de chiffres.
                        """)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }
}