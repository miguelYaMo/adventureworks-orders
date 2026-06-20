package com.adventureworks.orders.dto;

import com.adventureworks.orders.model.SalesOrder;
import java.math.BigDecimal;
import java.util.List;

public class OrderHistoryResult {
    private Integer customerId;
    private List<SalesOrder> orders;
    private BigDecimal totalSpent;
    private SalesOrder maxOrder;
    private String filePath;

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public List<SalesOrder> getOrders() { return orders; }
    public void setOrders(List<SalesOrder> orders) { this.orders = orders; }

    public BigDecimal getTotalSpent() { return totalSpent; }
    public void setTotalSpent(BigDecimal totalSpent) { this.totalSpent = totalSpent; }

    public SalesOrder getMaxOrder() { return maxOrder; }
    public void setMaxOrder(SalesOrder maxOrder) { this.maxOrder = maxOrder; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}