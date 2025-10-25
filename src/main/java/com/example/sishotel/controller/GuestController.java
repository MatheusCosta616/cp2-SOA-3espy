package com.example.sishotel.controller;

import com.example.sishotel.dto.GuestCreateUpdateDTO;
import com.example.sishotel.dto.GuestResponseDTO;
import com.example.sishotel.exception.ApiErrorResponse;
import com.example.sishotel.service.GuestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/guests")
@Tag(name = "Guests", description = "Operações de gerenciamento de hóspedes")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @Operation(summary = "Listar todos os hóspedes", description = "Retorna lista de todos os hóspedes ativos cadastrados")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<GuestResponseDTO>> findAll() {
        return ResponseEntity.ok(guestService.findAll());
    }

    @Operation(summary = "Buscar hóspede por ID", description = "Retorna os detalhes de um hóspede específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Hóspede encontrado"),
        @ApiResponse(responseCode = "404", description = "Hóspede não encontrado", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<GuestResponseDTO> findById(
            @Parameter(description = "ID do hóspede", required = true) @PathVariable String id) {
        return ResponseEntity.ok(guestService.findById(id));
    }

    @Operation(summary = "Cadastrar novo hóspede", description = "Cria um novo hóspede no sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Hóspede criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<GuestResponseDTO> create(@Valid @RequestBody GuestCreateUpdateDTO dto) {
        GuestResponseDTO created = guestService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Atualizar hóspede", description = "Atualiza os dados de um hóspede existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Hóspede atualizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Hóspede não encontrado", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<GuestResponseDTO> update(
            @Parameter(description = "ID do hóspede", required = true) @PathVariable String id,
            @Valid @RequestBody GuestCreateUpdateDTO dto) {
        GuestResponseDTO updated = guestService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Deletar hóspede", description = "Remove um hóspede do sistema (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Hóspede deletado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Hóspede não encontrado", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID do hóspede", required = true) @PathVariable String id) {
        guestService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
