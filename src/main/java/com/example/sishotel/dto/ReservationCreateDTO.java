package com.example.sishotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

@Schema(description = "DTO para criar uma nova reserva")
public class ReservationCreateDTO {
    @Schema(description = "ID do hóspede", example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotBlank(message = "Guest ID is required")
    private String guestId;

    @Schema(description = "ID do quarto", example = "223e4567-e89b-12d3-a456-426614174000", required = true)
    @NotBlank(message = "Room ID is required")
    private String roomId;

    @Schema(description = "Data prevista de check-in", example = "2025-10-26", required = true)
    @NotNull(message = "Check-in date is required")
    private LocalDate checkinExpected;

    @Schema(description = "Data prevista de check-out", example = "2025-10-28", required = true)
    @NotNull(message = "Check-out date is required")
    private LocalDate checkoutExpected;

    @Schema(description = "Número de hóspedes", example = "2", required = true)
    @NotNull(message = "Number of guests is required")
    @Positive(message = "Number of guests must be positive")
    private Integer numberOfGuests;

    public String getGuestId() { return guestId; }
    public void setGuestId(String guestId) { this.guestId = guestId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public LocalDate getCheckinExpected() { return checkinExpected; }
    public void setCheckinExpected(LocalDate checkinExpected) { this.checkinExpected = checkinExpected; }

    public LocalDate getCheckoutExpected() { return checkoutExpected; }
    public void setCheckoutExpected(LocalDate checkoutExpected) { this.checkoutExpected = checkoutExpected; }

    public Integer getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(Integer numberOfGuests) { this.numberOfGuests = numberOfGuests; }
}