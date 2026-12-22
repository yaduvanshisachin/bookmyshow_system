package com.sachin.bms.api;

import com.sachin.bms.domain.*;
import com.sachin.bms.repo.ShowSeatRepository;
import com.sachin.bms.service.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class BookingController {
    private final BookingService service;
    private final PaymentService payments;
    private final ShowSeatRepository seats;

    public BookingController(BookingService service, PaymentService payments, ShowSeatRepository seats) {
        this.service = service;
        this.payments = payments;
        this.seats = seats;
    }

    record SeatView(Long id, String seatNo, BigDecimal price, SeatStatus status) {}
    record HoldRequest(String userId, List<Long> seatIds) {}
    record PayRequest(String userId) {}

    @GetMapping("/shows/{showId}/seats")
    List<SeatView> seatMap(@PathVariable Long showId) {
        Instant now = Instant.now();
        return seats.findByShowIdOrderById(showId).stream().map(s -> new SeatView(
                s.getId(), s.getSeatNo(), s.getPrice(),
                s.getStatus() == SeatStatus.HELD && s.getHoldExpiresAt().isBefore(now)
                        ? SeatStatus.AVAILABLE : s.getStatus())).toList();
    }

    @PostMapping("/shows/{showId}/holds")
    @ResponseStatus(HttpStatus.CREATED)
    BookingService.Hold hold(@PathVariable Long showId, @RequestBody HoldRequest r) {
        return service.hold(showId, r.userId(), r.seatIds());
    }

    @PostMapping("/holds/{holdId}/payments")
    Payment pay(@PathVariable String holdId, @RequestBody PayRequest r) {
        return payments.start(holdId, r.userId());
    }

    @ExceptionHandler({ConflictException.class, PessimisticLockingFailureException.class,
            DataIntegrityViolationException.class})
    ProblemDetail conflict(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Request conflicts with current state");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badRequest(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
