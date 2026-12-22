package com.hexaware.genai.entity;

import java.math.BigDecimal;

public class AIModel {
    private int modelId;
    private String modelName;
    private String provider;
    private BigDecimal pricePer1000Tokens;
    private boolean approved;

    public AIModel() { }

    public AIModel(int modelId, String modelName, String provider, BigDecimal pricePer1000Tokens, boolean approved) {
        this.modelId = modelId;
        this.modelName = modelName;
        this.provider = provider;
        this.pricePer1000Tokens = pricePer1000Tokens;
        this.approved = approved;
    }

    public int getModelId() { return modelId; }
    public void setModelId(int modelId) { this.modelId = modelId; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public BigDecimal getPricePer1000Tokens() { return pricePer1000Tokens; }
    public void setPricePer1000Tokens(BigDecimal pricePer1000Tokens) { this.pricePer1000Tokens = pricePer1000Tokens; }
    public boolean getApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
}