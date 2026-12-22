package com.sachin.bms.repo;

import com.sachin.bms.domain.Payment;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;

public interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByHoldId(String holdId);
    List<Payment> findByStatus(Payment.Status status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.id = :id")
    Optional<Payment> lockById(String id);
}
