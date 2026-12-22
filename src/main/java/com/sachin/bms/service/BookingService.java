package com.sachin.bms.service;

import com.sachin.bms.domain.*;
import com.sachin.bms.repo.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private static final int MAX_SEATS = 10;
    private final ShowSeatRepository seats;
    private final BookingRepository bookings;
    private final Duration holdFor;

    public BookingService(ShowSeatRepository seats, BookingRepository bookings,
                          @Value("${booking.hold-minutes}") long minutes) {
        this.seats = seats;
        this.bookings = bookings;
        this.holdFor = Duration.ofMinutes(minutes);
    }

    public record Hold(String holdId, Instant expiresAt) {}

    @Transactional
    public Hold hold(Long showId, String userId, List<Long> seatIds) {
        List<Long> ids = seatIds.stream().distinct().sorted().toList();
        if (ids.isEmpty() || ids.size() > MAX_SEATS) {
            throw new IllegalArgumentException("Choose 1 to " + MAX_SEATS + " seats");
        }
        Instant now = Instant.now();
        Hold hold = new Hold(UUID.randomUUID().toString(), now.plus(holdFor));
        int taken = seats.hold(showId, ids, hold.holdId(), userId, hold.expiresAt(), now);
        if (taken != ids.size()) {
            throw new ConflictException("Some seats are unavailable"); // rolls back all
        }
        return hold;
    }

    /** Empty means the hold is no longer valid, so nothing was booked. */
    @Transactional
    public Optional<Booking> confirm(String holdId, String userId, String paymentId) {
        int updated = seats.confirm(holdId, userId, Instant.now());
        if (updated == 0) return Optional.empty();
        List<ShowSeat> held = seats.findByHoldId(holdId);
        if (updated != held.size()) {
            throw new IllegalStateException("Hold only partly valid"); // rolls back
        }
        BigDecimal total = held.stream().map(ShowSeat::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Optional.of(bookings.save(new Booking(holdId, userId, total, paymentId)));
    }
}
