package com.hexaware.genai.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UsageEvent {
    private int usageId;
    private int departmentId;
    private int userId;
    private int modelId;
    private int promptId;
    private int inputTokens;
    private int outputTokens;
    private BigDecimal totalCost;
    private LocalDateTime createdAt;

    public UsageEvent() { }

    public UsageEvent(int usageId, int departmentId, int userId, int modelId, int promptId, int inputTokens, int outputTokens, BigDecimal totalCost, LocalDateTime createdAt) {
        this.usageId = usageId;
        this.departmentId = departmentId;
        this.userId = userId;
        this.modelId = modelId;
        this.promptId = promptId;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.totalCost = totalCost;
        this.createdAt = createdAt;
    }

    public int getUsageId() { return usageId; }
    public void setUsageId(int usageId) { this.usageId = usageId; }
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getModelId() { return modelId; }
    public void setModelId(int modelId) { this.modelId = modelId; }
    public int getPromptId() { return promptId; }
    public void setPromptId(int promptId) { this.promptId = promptId; }
    public int getInputTokens() { return inputTokens; }
    public void setInputTokens(int inputTokens) { this.inputTokens = inputTokens; }
    public int getOutputTokens() { return outputTokens; }
    public void setOutputTokens(int outputTokens) { this.outputTokens = outputTokens; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}