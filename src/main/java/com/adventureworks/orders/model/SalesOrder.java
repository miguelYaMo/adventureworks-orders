package com.adventureworks.orders.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "SalesOrderHeader", schema = "Sales")
public class SalesOrder {

    @Id
    @Column(name = "SalesOrderID")
    private Integer salesOrderId;

    @Column(name = "OrderDate")
    private LocalDateTime orderDate;

    @Column(name = "Status")
    private Integer status;

    @Column(name = "TotalDue")
    private BigDecimal totalDue;

    @Column(name = "CustomerID")
    private Integer customerId;

    public SalesOrder() {}

    public Integer getSalesOrderId() { return salesOrderId; }
    public void setSalesOrderId(Integer salesOrderId) { this.salesOrderId = salesOrderId; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public BigDecimal getTotalDue() { return totalDue; }
    public void setTotalDue(BigDecimal totalDue) { this.totalDue = totalDue; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public String getStatusDescription() {
        if (status == null) return "Desconocido";
        return switch (status) {
            case 1 -> "En proceso";
            case 2 -> "Aprobada";
            case 3 -> "Pendiente de stock";
            case 4 -> "Rechazada";
            case 5 -> "Enviada";
            case 6 -> "Cancelada";
            default -> "Desconocido";
        };
    }
}