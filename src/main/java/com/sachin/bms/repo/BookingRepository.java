package com.sachin.bms.repo;

import com.sachin.bms.domain.Booking;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByHoldId(String holdId);
}
