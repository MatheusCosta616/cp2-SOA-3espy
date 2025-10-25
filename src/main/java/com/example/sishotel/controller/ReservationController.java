package com.example.sishotel.controller;

import com.example.sishotel.dto.ReservationCreateDTO;
import com.example.sishotel.dto.ReservationResponseDTO;
import com.example.sishotel.exception.ApiErrorResponse;
import com.example.sishotel.service.ReservationService;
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
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Operações de gerenciamento de reservas com FSM")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Listar todas as reservas", description = "Retorna lista de todas as reservas cadastradas")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    @GetMapping
    public ResponseEntity<List<ReservationResponseDTO>> findAll() {
        return ResponseEntity.ok(reservationService.findAll());
    }

    @Operation(summary = "Buscar reserva por ID", description = "Retorna os detalhes de uma reserva específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reserva encontrada"),
        @ApiResponse(responseCode = "404", description = "Reserva não encontrada", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> findById(
            @Parameter(description = "ID da reserva", required = true) @PathVariable String id) {
        return ResponseEntity.ok(reservationService.findById(id));
    }

    @Operation(summary = "Criar nova reserva", description = "Cria uma reserva validando datas, disponibilidade e capacidade")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Reserva criada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou regra de negócio violada", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Hóspede ou quarto não encontrado", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ReservationResponseDTO> create(@Valid @RequestBody ReservationCreateDTO dto) {
        ReservationResponseDTO created = reservationService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Realizar check-in", description = "Executa check-in de uma reserva confirmada (FSM: CONFIRMADA → ATIVA)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Check-in realizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Reserva não encontrada", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Estado inválido para check-in", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{id}/checkin")
    public ResponseEntity<ReservationResponseDTO> checkIn(
            @Parameter(description = "ID da reserva", required = true) @PathVariable String id) {
        ReservationResponseDTO updated = reservationService.checkIn(id);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Realizar check-out", description = "Executa check-out de uma reserva ativa (FSM: ATIVA → FINALIZADA)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Check-out realizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Reserva não encontrada", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Estado inválido para check-out", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{id}/checkout")
    public ResponseEntity<ReservationResponseDTO> checkOut(
            @Parameter(description = "ID da reserva", required = true) @PathVariable String id) {
        ReservationResponseDTO updated = reservationService.checkOut(id);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Cancelar reserva", description = "Cancela uma reserva confirmada ou ativa (FSM: CONFIRMADA/ATIVA → CANCELADA)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reserva cancelada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Reserva não encontrada", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Estado inválido para cancelamento", 
            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponseDTO> cancel(
            @Parameter(description = "ID da reserva", required = true) @PathVariable String id) {
        ReservationResponseDTO updated = reservationService.cancel(id);
        return ResponseEntity.ok(updated);
    }
}
