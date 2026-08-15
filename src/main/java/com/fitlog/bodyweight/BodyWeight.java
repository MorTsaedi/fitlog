package com.fitlog.bodyweight;

import com.fitlog.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

/**
 * A single bodyweight measurement logged by a user.
 */
@Entity
@Table(name = "body_weights")
public class BodyWeight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "weight_kg", nullable = false)
    private double weightKg;

    @Column(name = "recorded_on", nullable = false)
    private LocalDate recordedOn;

    @Column(length = 255)
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected BodyWeight() {
        // required by JPA
    }

    public BodyWeight(User user, double weightKg, LocalDate recordedOn, String note) {
        this.user = user;
        this.weightKg = weightKg;
        this.recordedOn = recordedOn;
        this.note = note;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public LocalDate getRecordedOn() {
        return recordedOn;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
