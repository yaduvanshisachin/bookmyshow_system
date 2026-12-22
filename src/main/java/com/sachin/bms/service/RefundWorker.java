package com.sachin.bms.service;

import com.sachin.bms.domain.Payment;
import com.sachin.bms.repo.PaymentRepository;
import org.slf4j.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.*;

/** Single-instance worker. The refund call is a stub. */
@Configuration
@EnableScheduling
public class RefundWorker {
    private static final Logger log = LoggerFactory.getLogger(RefundWorker.class);
    private final PaymentRepository payments;

    public RefundWorker(PaymentRepository payments) { this.payments = payments; }

    @Scheduled(fixedDelayString = "${payment.refund-delay-ms}")
    public void refundPending() {
        for (Payment p : payments.findByStatus(Payment.Status.REFUND_PENDING)) {
            // A real gateway call goes here, with p.getId() as its idempotency key.
            log.info("Refunding {} for payment {}", p.getAmount(), p.getId());
            p.setStatus(Payment.Status.REFUNDED);
            payments.save(p);
        }
    }
}
