package com.novastack.promptpulse.mcpserver.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usage_logs")
public class UsageLog {

    @Id
    private Long id;

    @Column(name = "engineer_id")
    private Long engineerId;

    @Column(name = "input_tokens")
    private long inputTokens;

    @Column(name = "output_tokens")
    private long outputTokens;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    protected UsageLog() {}

    public Long getId() { return id; }
    public Long getEngineerId() { return engineerId; }
    public long getInputTokens() { return inputTokens; }
    public long getOutputTokens() { return outputTokens; }
    public LocalDateTime getUsedAt() { return usedAt; }
}