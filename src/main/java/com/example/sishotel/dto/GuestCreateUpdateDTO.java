package com.example.sishotel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "DTO para criar ou atualizar um hóspede")
public class GuestCreateUpdateDTO {
    @Schema(description = "Nome completo do hóspede", example = "João da Silva", required = true)
    @NotBlank(message = "Full name is required")
    @Size(min = 3, max = 120, message = "Full name must be between 3 and 120 characters")
    private String fullName;

    @Schema(description = "Documento do hóspede (CPF, RG, Passaporte)", example = "12345678901", required = true)
    @NotBlank(message = "Document is required")
    @Size(min = 11, max = 30, message = "Document must be between 11 and 30 characters")
    private String document;

    @Schema(description = "Email do hóspede", example = "joao.silva@email.com", required = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 120, message = "Email must not exceed 120 characters")
    private String email;

    @Schema(description = "Telefone do hóspede", example = "(11) 98765-4321")
    @Size(max = 30, message = "Phone must not exceed 30 characters")
    private String phone;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDocument() { return document; }
    public void setDocument(String document) { this.document = document; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}