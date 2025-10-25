package com.example.sishotel.service.impl;

import com.example.sishotel.dto.RoomCreateUpdateDTO;
import com.example.sishotel.dto.RoomResponseDTO;
import com.example.sishotel.exception.ResourceNotFoundException;
import com.example.sishotel.model.Room;
import com.example.sishotel.model.RoomStatus;
import com.example.sishotel.model.RoomType;
import com.example.sishotel.repository.RoomRepository;
import com.example.sishotel.service.RoomService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    public RoomServiceImpl(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponseDTO> findAll() {
        return roomRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponseDTO findById(String id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + id));
        return toDTO(room);
    }

    @Override
    @Transactional
    public RoomResponseDTO create(RoomCreateUpdateDTO dto) {
        Room room = new Room();
        room.setId(UUID.randomUUID().toString());
        room.setNumber(dto.getNumber());
        room.setType(RoomType.valueOf(dto.getType()));
        room.setCapacity(dto.getCapacity());
        room.setPricePerNight(dto.getPricePerNight());
        room.setStatus(RoomStatus.ATIVO);
        
        Room saved = roomRepository.save(room);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public RoomResponseDTO update(String id, RoomCreateUpdateDTO dto) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quarto não encontrado com ID: " + id));
        
        room.setNumber(dto.getNumber());
        room.setType(RoomType.valueOf(dto.getType()));
        room.setCapacity(dto.getCapacity());
        room.setPricePerNight(dto.getPricePerNight());
        if (dto.getStatus() != null) {
            room.setStatus(RoomStatus.valueOf(dto.getStatus()));
        }
        
        Room updated = roomRepository.save(room);
        return toDTO(updated);
    }

    @Override
    @Transactional
    public void delete(String id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Quarto não encontrado com ID: " + id);
        }
        Room room = roomRepository.findById(id).get();
        room.setStatus(RoomStatus.INATIVO);
        roomRepository.save(room);
    }

    private RoomResponseDTO toDTO(Room room) {
        return new RoomResponseDTO(
                room.getId(),
                room.getNumber(),
                room.getType().name(),
                room.getCapacity(),
                room.getPricePerNight(),
                room.getStatus().name()
        );
    }
}
