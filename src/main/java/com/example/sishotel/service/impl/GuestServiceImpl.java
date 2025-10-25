package com.example.sishotel.service.impl;

import com.example.sishotel.dto.GuestCreateUpdateDTO;
import com.example.sishotel.dto.GuestResponseDTO;
import com.example.sishotel.exception.ResourceNotFoundException;
import com.example.sishotel.model.Guest;
import com.example.sishotel.repository.GuestRepository;
import com.example.sishotel.service.GuestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GuestServiceImpl implements GuestService {

    private final GuestRepository guestRepository;

    public GuestServiceImpl(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuestResponseDTO> findAll() {
        return guestRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public GuestResponseDTO findById(String id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hóspede não encontrado com ID: " + id));
        return toDTO(guest);
    }

    @Override
    @Transactional
    public GuestResponseDTO create(GuestCreateUpdateDTO dto) {
        Guest guest = new Guest();
        guest.setId(UUID.randomUUID().toString());
        guest.setFullName(dto.getFullName());
        guest.setDocument(dto.getDocument());
        guest.setEmail(dto.getEmail());
        guest.setPhone(dto.getPhone());
        
        Guest saved = guestRepository.save(guest);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public GuestResponseDTO update(String id, GuestCreateUpdateDTO dto) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hóspede não encontrado com ID: " + id));
        
        guest.setFullName(dto.getFullName());
        guest.setDocument(dto.getDocument());
        guest.setEmail(dto.getEmail());
        guest.setPhone(dto.getPhone());
        
        Guest updated = guestRepository.save(guest);
        return toDTO(updated);
    }

    @Override
    @Transactional
    public void delete(String id) {
        if (!guestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hóspede não encontrado com ID: " + id);
        }
        guestRepository.deleteById(id);
    }

    private GuestResponseDTO toDTO(Guest guest) {
        return new GuestResponseDTO(
                guest.getId(),
                guest.getFullName(),
                guest.getDocument(),
                guest.getEmail(),
                guest.getPhone(),
                guest.getCreatedAt()
        );
    }
}
