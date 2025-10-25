package com.example.sishotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "DTO para criar ou atualizar um quarto")
public class RoomCreateUpdateDTO {
    @Schema(description = "Número do quarto", example = "101", required = true)
    @NotNull(message = "Room number is required")
    @Positive(message = "Room number must be positive")
    private Integer number;

    @Schema(description = "Tipo do quarto (SINGLE, DOUBLE, SUITE)", example = "DOUBLE", required = true, allowableValues = {"SINGLE", "DOUBLE", "SUITE"})
    @NotNull(message = "Room type is required")
    private String type;

    @Schema(description = "Capacidade máxima de hóspedes", example = "2", required = true)
    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be positive")
    private Integer capacity;

    @Schema(description = "Preço por noite", example = "250.00", required = true)
    @NotNull(message = "Price per night is required")
    @Positive(message = "Price per night must be positive")
    private Double pricePerNight;

    @Schema(description = "Status do quarto (DISPONIVEL, OCUPADO, MANUTENCAO)", example = "DISPONIVEL", allowableValues = {"DISPONIVEL", "OCUPADO", "MANUTENCAO"})
    private String status;

    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(Double pricePerNight) { this.pricePerNight = pricePerNight; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}