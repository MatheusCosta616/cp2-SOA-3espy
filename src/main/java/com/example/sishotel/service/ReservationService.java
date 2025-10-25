package com.example.sishotel.service;

import com.example.sishotel.dto.ReservationCreateDTO;
import com.example.sishotel.dto.ReservationResponseDTO;

import java.util.List;

public interface ReservationService {
    List<ReservationResponseDTO> findAll();
    ReservationResponseDTO findById(String id);
    ReservationResponseDTO create(ReservationCreateDTO dto);
    ReservationResponseDTO checkIn(String id);
    ReservationResponseDTO checkOut(String id);
    ReservationResponseDTO cancel(String id);
}
