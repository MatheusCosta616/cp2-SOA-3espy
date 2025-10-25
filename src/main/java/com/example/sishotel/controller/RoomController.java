package com.example.sishotel.controller;

import com.example.sishotel.dto.RoomCreateUpdateDTO;
import com.example.sishotel.dto.RoomResponseDTO;
import com.example.sishotel.exception.ApiErrorResponse;
import com.example.sishotel.service.RoomService;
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
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "Operações de gerenciamento de quartos")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @Operation(summary = "Listar todos os quartos", description = "Retorna lista de todos os quartos ativos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<RoomResponseDTO>> findAll() {
        return ResponseEntity.ok(roomService.findAll());
    }

    @Operation(summary = "Buscar quarto por ID", description = "Retorna os detalhes de um quarto específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Quarto encontrado"),
        @ApiResponse(responseCode = "404", description = "Quarto não encontrado", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> findById(
            @Parameter(description = "ID do quarto", required = true) @PathVariable String id) {
        return ResponseEntity.ok(roomService.findById(id));
    }

    @Operation(summary = "Cadastrar novo quarto", description = "Cria um novo quarto no sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Quarto criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<RoomResponseDTO> create(@Valid @RequestBody RoomCreateUpdateDTO dto) {
        RoomResponseDTO created = roomService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Atualizar quarto", description = "Atualiza os dados de um quarto existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Quarto atualizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Quarto não encontrado", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> update(
            @Parameter(description = "ID do quarto", required = true) @PathVariable String id,
            @Valid @RequestBody RoomCreateUpdateDTO dto) {
        RoomResponseDTO updated = roomService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Deletar quarto", description = "Remove um quarto do sistema (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Quarto deletado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Quarto não encontrado", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID do quarto", required = true) @PathVariable String id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
