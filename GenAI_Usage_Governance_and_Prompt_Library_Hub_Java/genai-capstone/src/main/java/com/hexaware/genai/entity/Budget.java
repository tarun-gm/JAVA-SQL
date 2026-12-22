package com.hexaware.genai.entity;

import java.math.BigDecimal;
import java.time.YearMonth;

public class Budget {
    private int budgetId;
    private int departmentId;
    private YearMonth budgetMonth;
    private BigDecimal budgetAmount;

    public Budget() { }

    public Budget(int budgetId, int departmentId, YearMonth budgetMonth, BigDecimal budgetAmount) {
        this.budgetId = budgetId;
        this.departmentId = departmentId;
        this.budgetMonth = budgetMonth;
        this.budgetAmount = budgetAmount;
    }

    public int getBudgetId() { return budgetId; }
    public void setBudgetId(int budgetId) { this.budgetId = budgetId; }
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
    public YearMonth getBudgetMonth() { return budgetMonth; }
    public void setBudgetMonth(YearMonth budgetMonth) { this.budgetMonth = budgetMonth; }
    public BigDecimal getBudgetAmount() { return budgetAmount; }
    public void setBudgetAmount(BigDecimal budgetAmount) { this.budgetAmount = budgetAmount; }
}