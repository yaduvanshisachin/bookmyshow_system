package com.sachin.bms.repo;

import com.sachin.bms.domain.ShowSeat;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.*;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowIdOrderById(Long showId);
    List<ShowSeat> findByHoldId(String holdId);

    /** Atomic compare-and-set: only free or expired seats are taken. */
    @Modifying(clearAutomatically = true)
    @Query("""
        update ShowSeat s set s.status = com.sachin.bms.domain.SeatStatus.HELD, s.holdId = :holdId,
               s.heldBy = :userId, s.holdExpiresAt = :expiresAt
        where s.showId = :showId and s.id in :ids
          and (s.status = com.sachin.bms.domain.SeatStatus.AVAILABLE
               or (s.status = com.sachin.bms.domain.SeatStatus.HELD and s.holdExpiresAt < :now))
        """)
    int hold(Long showId, List<Long> ids, String holdId, String userId, Instant expiresAt, Instant now);

    @Modifying(clearAutomatically = true)
    @Query("""
        update ShowSeat s set s.status = com.sachin.bms.domain.SeatStatus.BOOKED
        where s.holdId = :holdId and s.heldBy = :userId
          and s.status = com.sachin.bms.domain.SeatStatus.HELD and s.holdExpiresAt >= :now
        """)
    int confirm(String holdId, String userId, Instant now);
}
