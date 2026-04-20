package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Budget {
    private int id;
    private int userId;
    private Integer categoryId;
    private BigDecimal amount;
    private String month;
    private Timestamp createdAt;

    private String categoryName;
    private BigDecimal spent;

    public Budget() {}

    public Budget(int userId, Integer categoryId, BigDecimal amount, String month) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.month = month;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getSpent() {
        return spent;
    }

    public void setSpent(BigDecimal spent) {
        this.spent = spent;
    }

    public BigDecimal getRemaining() {
        if (amount == null || spent == null) return amount;
        return amount.subtract(spent);
    }

    @Override
    public String toString() {
        return categoryName + ": " + amount + " (" + month + ")";
    }
}
