package com.hexaware.genai.entity;

public class PromptTemplate {
    private int promptId;
    private int authorId;
    private String title;
    private String promptText;
    private String status;

    public PromptTemplate() { }

    public PromptTemplate(int promptId, int authorId, String title, String promptText, String status) {
        this.promptId = promptId;
        this.authorId = authorId;
        this.title = title;
        this.promptText = promptText;
        this.status = status;
    }

    public int getPromptId() { return promptId; }
    public void setPromptId(int promptId) { this.promptId = promptId; }
    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPromptText() { return promptText; }
    public void setPromptText(String promptText) { this.promptText = promptText; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}