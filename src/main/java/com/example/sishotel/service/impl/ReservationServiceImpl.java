package com.example.sishotel.service.impl;

import com.example.sishotel.dto.ReservationCreateDTO;
import com.example.sishotel.dto.ReservationResponseDTO;
import com.example.sishotel.exception.*;
import com.example.sishotel.model.*;
import com.example.sishotel.repository.GuestRepository;
import com.example.sishotel.repository.ReservationRepository;
import com.example.sishotel.repository.RoomRepository;
import com.example.sishotel.service.ReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final RoomRepository roomRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                  GuestRepository guestRepository,
                                  RoomRepository roomRepository) {
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(String id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));
        return toDTO(reservation);
    }

    @Override
    @Transactional
    public ReservationResponseDTO create(ReservationCreateDTO dto) {
        if (!dto.getCheckoutExpected().isAfter(dto.getCheckinExpected())) {
            throw new InvalidDateRangeException("Data de check-out deve ser posterior à data de check-in");
        }

        Guest guest = guestRepository.findById(dto.getGuestId())
                .orElseThrow(() -> new ResourceNotFoundException("Hóspede não encontrado com ID: " + dto.getGuestId()));

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + dto.getRoomId()));

        if (room.getStatus() != RoomStatus.ATIVO) {
            throw new RoomUnavailableException("Quarto está inativo");
        }

        if (room.getCapacity() < 1) {
            throw new CapacityExceededException("Capacidade do quarto insuficiente");
        }

        List<Reservation> overlapping = reservationRepository.findByRoomIdAndStatusNot(
                dto.getRoomId(), 
                ReservationStatus.CANCELED
        );

        for (Reservation existing : overlapping) {
            if (datesOverlap(dto.getCheckinExpected(), dto.getCheckoutExpected(),
                            existing.getCheckinExpected(), existing.getCheckoutExpected())) {
                throw new RoomUnavailableException("Quarto não disponível no período solicitado");
            }
        }

        Reservation reservation = new Reservation();
        reservation.setId(UUID.randomUUID().toString());
        reservation.setGuestId(dto.getGuestId());
        reservation.setRoomId(dto.getRoomId());
        reservation.setCheckinExpected(dto.getCheckinExpected());
        reservation.setCheckoutExpected(dto.getCheckoutExpected());
        reservation.setStatus(ReservationStatus.CREATED);

        long days = ChronoUnit.DAYS.between(dto.getCheckinExpected(), dto.getCheckoutExpected());
        reservation.setEstimatedAmount(days * room.getPricePerNight());

        Reservation saved = reservationRepository.save(reservation);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public ReservationResponseDTO checkIn(String id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));

        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException("Check-in só é permitido para reservas no status CREATED");
        }

        LocalDate today = LocalDate.now();
        if (!today.equals(reservation.getCheckinExpected())) {
            throw new InvalidReservationStateException("Check-in só permitido na data prevista: " + reservation.getCheckinExpected());
        }

        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservation.setCheckinAt(Instant.now());
        reservation.setUpdatedAt(Instant.now());

        Reservation updated = reservationRepository.save(reservation);
        return toDTO(updated);
    }

    @Override
    @Transactional
    public ReservationResponseDTO checkOut(String id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));

        if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new InvalidReservationStateException("Check-out só é permitido para reservas no status CHECKED_IN");
        }

        Room room = roomRepository.findById(reservation.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado"));

        Instant checkinAt = reservation.getCheckinAt();
        Instant checkoutAt = Instant.now();
        
        long daysBetween = ChronoUnit.DAYS.between(
                checkinAt.truncatedTo(ChronoUnit.DAYS), 
                checkoutAt.truncatedTo(ChronoUnit.DAYS)
        );
        long diarias = Math.max(1, daysBetween);
        double valorFinal = diarias * room.getPricePerNight();

        reservation.setStatus(ReservationStatus.CHECKED_OUT);
        reservation.setCheckoutAt(checkoutAt);
        reservation.setFinalAmount(valorFinal);
        reservation.setUpdatedAt(Instant.now());

        Reservation updated = reservationRepository.save(reservation);
        return toDTO(updated);
    }

    @Override
    @Transactional
    public ReservationResponseDTO cancel(String id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva não encontrada com ID: " + id));

        if (reservation.getStatus() != ReservationStatus.CREATED) {
            throw new InvalidReservationStateException("Cancelamento só é permitido para reservas no status CREATED (antes do check-in)");
        }

        reservation.setStatus(ReservationStatus.CANCELED);
        reservation.setUpdatedAt(Instant.now());

        Reservation updated = reservationRepository.save(reservation);
        return toDTO(updated);
    }

    private boolean datesOverlap(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private ReservationResponseDTO toDTO(Reservation reservation) {
        return new ReservationResponseDTO(
                reservation.getId(),
                reservation.getGuestId(),
                reservation.getRoomId(),
                reservation.getCheckinExpected(),
                reservation.getCheckoutExpected(),
                reservation.getCheckinAt(),
                reservation.getCheckoutAt(),
                reservation.getStatus().name(),
                reservation.getEstimatedAmount(),
                reservation.getFinalAmount(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
}
