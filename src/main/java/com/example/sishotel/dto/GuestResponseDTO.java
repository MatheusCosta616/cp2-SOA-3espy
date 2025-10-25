package com.example.sishotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "DTO de resposta com dados do hóspede")
public class GuestResponseDTO {
    @Schema(description = "ID único do hóspede", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;
    
    @Schema(description = "Nome completo do hóspede", example = "João da Silva")
    private String fullName;
    
    @Schema(description = "Documento do hóspede", example = "12345678901")
    private String document;
    
    @Schema(description = "Email do hóspede", example = "joao.silva@email.com")
    private String email;
    
    @Schema(description = "Telefone do hóspede", example = "(11) 98765-4321")
    private String phone;
    
    @Schema(description = "Data de criação do cadastro", example = "2025-10-25T10:00:00Z")
    private Instant createdAt;

    public GuestResponseDTO(String id, String fullName, String document, String email, String phone, Instant createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.document = document;
        this.email = email;
        this.phone = phone;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getDocument() { return document; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Instant getCreatedAt() { return createdAt; }
}