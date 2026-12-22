package com.hexaware.genai.dao;
import com.hexaware.genai.exception.GovernanceException;
import java.math.BigDecimal;
import java.util.List;

public interface IGovernanceService {
    int addDepartment(String name, String description) throws GovernanceException;
    int addUser(int departmentId, String name, String email, String role) throws GovernanceException;
    int addModel(String name, String provider, BigDecimal pricePer1000, boolean approved) throws GovernanceException;
    int createPrompt(int authorId, String title, String promptText) throws GovernanceException;
    void updatePromptStatus(int promptId, String status) throws GovernanceException;
    int addTag(String tagName) throws GovernanceException;
    void attachTag(int promptId, int tagId) throws GovernanceException;
    void setBudget(int departmentId, String month, BigDecimal amount) throws GovernanceException;
    BigDecimal logUsage(int departmentId, int userId, int modelId, int promptId, int inputTokens, int outputTokens) throws GovernanceException;
    int createViolation(int usageId, String type, String description) throws GovernanceException;
    void resolveViolation(int violationId, String resolutionNote) throws GovernanceException;
    List<String> reportCostByDepartment(String month) throws GovernanceException;
    List<String> reportMostUsedPrompts() throws GovernanceException;
    List<String> reportViolationsByType() throws GovernanceException;
    List<String> listPrompts() throws GovernanceException;
    List<String> listViolations() throws GovernanceException;
}
