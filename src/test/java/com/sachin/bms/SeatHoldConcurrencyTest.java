package com.sachin.bms;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sachin.bms.repo.ShowSeatRepository;
import com.sachin.bms.service.BookingService;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SeatHoldConcurrencyTest {
    @Autowired BookingService service;
    @Autowired ShowSeatRepository seats;

    @Test
    void onlyOneUserGetsTheSeat() throws Exception {
        var seat = seats.findAll().get(0);
        Long showId = 1L;
        var pool = Executors.newFixedThreadPool(20);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            String user = "u" + i;
            tasks.add(() -> {
                try {
                    service.hold(showId, user, List.of(seat.getId()));
                    return true;
                } catch (RuntimeException e) {
                    return false;
                }
            });
        }
        int winners = 0;
        for (var f : pool.invokeAll(tasks)) if (f.get()) winners++;
        pool.shutdown();
        assertEquals(1, winners);
    }
}
