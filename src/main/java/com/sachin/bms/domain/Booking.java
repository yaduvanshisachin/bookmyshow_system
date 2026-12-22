package com.sachin.bms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String holdId;
    private String userId;
    private BigDecimal amount;
    private String paymentRef;

    protected Booking() {}
    public Booking(String holdId, String userId, BigDecimal amount, String paymentRef) {
        this.holdId = holdId;
        this.userId = userId;
        this.amount = amount;
        this.paymentRef = paymentRef;
    }
    public Long getId() { return id; }
    public String getHoldId() { return holdId; }
    public String getUserId() { return userId; }
    public BigDecimal getAmount() { return amount; }
    public String getPaymentRef() { return paymentRef; }
}
