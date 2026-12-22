package com.sachin.bms.service;

import com.sachin.bms.domain.*;
import com.sachin.bms.domain.Payment.Status;
import com.sachin.bms.repo.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private final PaymentRepository payments;
    private final ShowSeatRepository seats;
    private final BookingService bookings;

    public PaymentService(PaymentRepository payments, ShowSeatRepository seats, BookingService bookings) {
        this.payments = payments;
        this.seats = seats;
        this.bookings = bookings;
    }

    @Transactional
    public Payment start(String holdId, String userId) {
        List<ShowSeat> held = seats.findByHoldId(holdId);
        boolean valid = !held.isEmpty() && held.stream().allMatch(s ->
                s.getStatus() == SeatStatus.HELD && s.getHeldBy().equals(userId)
                        && s.getHoldExpiresAt().isAfter(Instant.now()));
        if (!valid) throw new ConflictException("Hold expired or not found");
        BigDecimal total = held.stream().map(ShowSeat::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        return payments.findByHoldId(holdId)
                .orElseGet(() -> payments.save(new Payment(holdId, userId, total)));
    }

    /** Idempotent: the row lock serialises duplicate webhooks. */
    @Transactional
    public Status handle(String paymentId, boolean success) {
        Payment p = lock(paymentId);
        if (p.getStatus() != Status.PENDING && p.getStatus() != Status.FAILED) {
            return p.getStatus(); // already processed
        }
        if (!success) {
            p.setStatus(Status.FAILED);
            return Status.FAILED;
        }
        boolean booked = bookings.confirm(p.getHoldId(), p.getUserId(), p.getId()).isPresent();
        p = lock(paymentId); // confirm() clears the persistence context
        p.setStatus(booked ? Status.SUCCEEDED : Status.REFUND_PENDING);
        return p.getStatus();
    }

    private Payment lock(String id) {
        return payments.lockById(id).orElseThrow(() -> new IllegalArgumentException("Unknown payment"));
    }
}
