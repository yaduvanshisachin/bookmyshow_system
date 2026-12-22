package com.sachin.bms.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"showId", "seatNo"}))
public class ShowSeat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long showId;
    private String seatNo;
    private BigDecimal price;
    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;
    private String holdId;
    private String heldBy;
    private Instant holdExpiresAt;

    protected ShowSeat() {}
    public ShowSeat(Long showId, String seatNo, BigDecimal price) {
        this.showId = showId;
        this.seatNo = seatNo;
        this.price = price;
    }
    public Long getId() { return id; }
    public String getSeatNo() { return seatNo; }
    public BigDecimal getPrice() { return price; }
    public SeatStatus getStatus() { return status; }
    public String getHeldBy() { return heldBy; }
    public Instant getHoldExpiresAt() { return holdExpiresAt; }
}
