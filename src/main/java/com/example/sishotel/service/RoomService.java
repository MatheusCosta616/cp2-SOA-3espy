package com.example.sishotel.service;

import com.example.sishotel.dto.RoomCreateUpdateDTO;
import com.example.sishotel.dto.RoomResponseDTO;

import java.util.List;

public interface RoomService {
    List<RoomResponseDTO> findAll();
    RoomResponseDTO findById(String id);
    RoomResponseDTO create(RoomCreateUpdateDTO dto);
    RoomResponseDTO update(String id, RoomCreateUpdateDTO dto);
    void delete(String id);
}
