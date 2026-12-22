package com.sachin.bms.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "shows")
public class Show {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String movie;
    private String theatre;
    private Instant startsAt;

    protected Show() {}
    public Show(String movie, String theatre, Instant startsAt) {
        this.movie = movie;
        this.theatre = theatre;
        this.startsAt = startsAt;
    }
    public Long getId() { return id; }
    public String getMovie() { return movie; }
    public String getTheatre() { return theatre; }
    public Instant getStartsAt() { return startsAt; }
}
