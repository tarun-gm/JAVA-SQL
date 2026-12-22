package com.hexaware.genai.entity;

import java.time.LocalDateTime;

public class Violation {
    private int violationId;
    private int usageId;
    private String violationType;
    private String description;
    private String status;
    private String resolutionNote;
    private LocalDateTime createdAt;

    public Violation() { }

    public Violation(int violationId, int usageId, String violationType, String description, String status, String resolutionNote, LocalDateTime createdAt) {
        this.violationId = violationId;
        this.usageId = usageId;
        this.violationType = violationType;
        this.description = description;
        this.status = status;
        this.resolutionNote = resolutionNote;
        this.createdAt = createdAt;
    }

    public int getViolationId() { return violationId; }
    public void setViolationId(int violationId) { this.violationId = violationId; }
    public int getUsageId() { return usageId; }
    public void setUsageId(int usageId) { this.usageId = usageId; }
    public String getViolationType() { return violationType; }
    public void setViolationType(String violationType) { this.violationType = violationType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String resolutionNote) { this.resolutionNote = resolutionNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}