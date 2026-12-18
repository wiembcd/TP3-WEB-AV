package com.novastack.promptpulse.dto;

public record UsageRequest(Long engineerId, Long modelId,
                           long inputTokens, long outputTokens, String purpose) {
}