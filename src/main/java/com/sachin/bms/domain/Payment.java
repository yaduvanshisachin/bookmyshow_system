package com.sachin.bms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Payment {
    public enum Status { PENDING, FAILED, SUCCEEDED, REFUND_PENDING, REFUNDED }

    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(unique = true, nullable = false)
    private String holdId;
    private String userId;
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    protected Payment() {}
    public Payment(String holdId, String userId, BigDecimal amount) {
        this.holdId = holdId;
        this.userId = userId;
        this.amount = amount;
    }
    public String getId() { return id; }
    public String getHoldId() { return holdId; }
    public String getUserId() { return userId; }
    public BigDecimal getAmount() { return amount; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
