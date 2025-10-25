package com.example.sishotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO de resposta com dados do quarto")
public class RoomResponseDTO {
    @Schema(description = "ID único do quarto", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;
    
    @Schema(description = "Número do quarto", example = "101")
    private Integer number;
    
    @Schema(description = "Tipo do quarto", example = "DOUBLE")
    private String type;
    
    @Schema(description = "Capacidade máxima de hóspedes", example = "2")
    private Integer capacity;
    
    @Schema(description = "Preço por noite", example = "250.00")
    private Double pricePerNight;
    
    @Schema(description = "Status atual do quarto", example = "DISPONIVEL")
    private String status;

    public RoomResponseDTO(String id, Integer number, String type, Integer capacity, Double pricePerNight, String status) {
        this.id = id;
        this.number = number;
        this.type = type;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.status = status;
    }

    public String getId() { return id; }
    public Integer getNumber() { return number; }
    public String getType() { return type; }
    public Integer getCapacity() { return capacity; }
    public Double getPricePerNight() { return pricePerNight; }
    public String getStatus() { return status; }
}