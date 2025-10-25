package com.example.sishotel.service;

import com.example.sishotel.dto.GuestCreateUpdateDTO;
import com.example.sishotel.dto.GuestResponseDTO;

import java.util.List;

public interface GuestService {
    List<GuestResponseDTO> findAll();
    GuestResponseDTO findById(String id);
    GuestResponseDTO create(GuestCreateUpdateDTO dto);
    GuestResponseDTO update(String id, GuestCreateUpdateDTO dto);
    void delete(String id);
}
