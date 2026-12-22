package com.sachin.bms;

import com.sachin.bms.domain.*;
import com.sachin.bms.repo.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookingApplication.class, args);
    }

    @Bean
    CommandLineRunner seed(ShowRepository shows, ShowSeatRepository seats) {
        return args -> {
            Show show = shows.save(new Show("Interstellar", "PVR Phoenix", Instant.now().plus(1, ChronoUnit.DAYS)));
            for (int i = 1; i <= 20; i++) {
                seats.save(new ShowSeat(show.getId(), "A" + i, new BigDecimal("250.00")));
            }
        };
    }
}
