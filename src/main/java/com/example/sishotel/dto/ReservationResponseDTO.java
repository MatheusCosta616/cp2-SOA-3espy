package com.example.sishotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "DTO de resposta com dados da reserva")
public class ReservationResponseDTO {
    @Schema(description = "ID único da reserva", example = "323e4567-e89b-12d3-a456-426614174000")
    private String id;
    
    @Schema(description = "ID do hóspede", example = "123e4567-e89b-12d3-a456-426614174000")
    private String guestId;
    
    @Schema(description = "ID do quarto", example = "223e4567-e89b-12d3-a456-426614174000")
    private String roomId;
    
    @Schema(description = "Data prevista de check-in", example = "2025-10-26")
    private LocalDate checkinExpected;
    
    @Schema(description = "Data prevista de check-out", example = "2025-10-28")
    private LocalDate checkoutExpected;
    
    @Schema(description = "Data/hora real do check-in", example = "2025-10-26T14:00:00Z")
    private Instant checkinAt;
    
    @Schema(description = "Data/hora real do check-out", example = "2025-10-28T11:00:00Z")
    private Instant checkoutAt;
    
    @Schema(description = "Status da reserva (CONFIRMADA, ATIVA, FINALIZADA, CANCELADA)", example = "CONFIRMADA")
    private String status;
    
    @Schema(description = "Valor estimado da reserva", example = "500.00")
    private Double estimatedAmount;
    
    @Schema(description = "Valor final cobrado", example = "500.00")
    private Double finalAmount;
    
    @Schema(description = "Data de criação da reserva", example = "2025-10-25T10:00:00Z")
    private Instant createdAt;
    
    @Schema(description = "Data da última atualização", example = "2025-10-25T10:00:00Z")
    private Instant updatedAt;

    public ReservationResponseDTO(String id, String guestId, String roomId, LocalDate checkinExpected,
                                  LocalDate checkoutExpected, Instant checkinAt, Instant checkoutAt,
                                  String status, Double estimatedAmount, Double finalAmount,
                                  Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.guestId = guestId;
        this.roomId = roomId;
        this.checkinExpected = checkinExpected;
        this.checkoutExpected = checkoutExpected;
        this.checkinAt = checkinAt;
        this.checkoutAt = checkoutAt;
        this.status = status;
        this.estimatedAmount = estimatedAmount;
        this.finalAmount = finalAmount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public String getGuestId() { return guestId; }
    public String getRoomId() { return roomId; }
    public LocalDate getCheckinExpected() { return checkinExpected; }
    public LocalDate getCheckoutExpected() { return checkoutExpected; }
    public Instant getCheckinAt() { return checkinAt; }
    public Instant getCheckoutAt() { return checkoutAt; }
    public String getStatus() { return status; }
    public Double getEstimatedAmount() { return estimatedAmount; }
    public Double getFinalAmount() { return finalAmount; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}