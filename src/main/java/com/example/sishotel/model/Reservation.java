package com.example.sishotel.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "guest_id", length = 36, nullable = false)
    private String guestId;

    @Column(name = "room_id", length = 36, nullable = false)
    private String roomId;

    @Column(name = "checkin_expected", nullable = false)
    private LocalDate checkinExpected;

    @Column(name = "checkout_expected", nullable = false)
    private LocalDate checkoutExpected;

    @Column(name = "checkin_at")
    private Instant checkinAt;

    @Column(name = "checkout_at")
    private Instant checkoutAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "estimated_amount")
    private Double estimatedAmount;

    @Column(name = "final_amount")
    private Double finalAmount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    public Reservation() {}

    public Reservation(String id, String guestId, String roomId, LocalDate checkinExpected, LocalDate checkoutExpected) {
        this.id = id;
        this.guestId = guestId;
        this.roomId = roomId;
        this.checkinExpected = checkinExpected;
        this.checkoutExpected = checkoutExpected;
        this.status = ReservationStatus.CREATED;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public LocalDate getCheckinExpected() { return checkinExpected; }
    public void setCheckinExpected(LocalDate checkinExpected) { this.checkinExpected = checkinExpected; }

    public LocalDate getCheckoutExpected() { return checkoutExpected; }
    public void setCheckoutExpected(LocalDate checkoutExpected) { this.checkoutExpected = checkoutExpected; }

    public Instant getCheckinAt() { return checkinAt; }
    public void setCheckinAt(Instant checkinAt) { this.checkinAt = checkinAt; }

    public Instant getCheckoutAt() { return checkoutAt; }
    public void setCheckoutAt(Instant checkoutAt) { this.checkoutAt = checkoutAt; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public Double getEstimatedAmount() { return estimatedAmount; }
    public void setEstimatedAmount(Double estimatedAmount) { this.estimatedAmount = estimatedAmount; }

    public Double getFinalAmount() { return finalAmount; }
    public void setFinalAmount(Double finalAmount) { this.finalAmount = finalAmount; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}