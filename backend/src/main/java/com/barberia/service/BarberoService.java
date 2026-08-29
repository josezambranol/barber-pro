package com.barberia.service;

import com.barberia.dto.barbero.BarberoRequest;
import com.barberia.dto.barbero.BarberoResponse;
import com.barberia.exception.BadRequestException;
import com.barberia.exception.ResourceNotFoundException;
import com.barberia.model.entity.Barbero;
import com.barberia.model.entity.User;
import com.barberia.model.enums.Role;
import com.barberia.repository.BarberoRepository;
import com.barberia.repository.CalificacionRepository;
import com.barberia.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BarberoService {

    private final BarberoRepository barberoRepository;
    private final UserRepository userRepository;
    private final CalificacionRepository calificacionRepository;

    @Transactional(readOnly = true)
    public List<BarberoResponse> getAllActiveBarberos() {
        return barberoRepository.findAllActiveWithUser().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BarberoResponse getBarberoById(Long id) {
        Barbero barbero = barberoRepository.findByIdWithUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barbero no encontrado con ID: " + id));
        return mapToResponse(barbero);
    }

    @Transactional(readOnly = true)
    public Barbero getEntityById(Long id) {
        return barberoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barbero no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public Barbero getEntityByUserId(Long userId) {
        return barberoRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil de barbero no encontrado para el usuario con ID: " + userId));
    }

    @Transactional
    public BarberoResponse createBarbero(BarberoRequest request) {
        User user = userRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + request.getUsuarioId()));

        if (barberoRepository.findByUser(user).isPresent()) {
            throw new BadRequestException("Este usuario ya tiene un perfil de barbero asociado");
        }

        // Asegurar rol BARBERO
        if (user.getRol() != Role.BARBERO) {
            user.setRol(Role.BARBERO);
            userRepository.save(user);
        }

        Barbero barbero = Barbero.builder()
                .user(user)
                .especialidad(request.getEspecialidad().trim())
                .biografia(request.getBiografia() != null ? request.getBiografia().trim() : null)
                .fotoUrl(request.getFotoUrl())
                .activo(true)
                .build();

        Barbero saved = barberoRepository.save(barbero);
        return mapToResponse(saved);
    }

    @Transactional
    public BarberoResponse updateBarbero(Long id, BarberoRequest request) {
        Barbero barbero = barberoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barbero no encontrado con ID: " + id));

        barbero.setEspecialidad(request.getEspecialidad().trim());
        barbero.setBiografia(request.getBiografia() != null ? request.getBiografia().trim() : null);
        if (request.getFotoUrl() != null && !request.getFotoUrl().isBlank()) {
            barbero.setFotoUrl(request.getFotoUrl());
        }

        return mapToResponse(barberoRepository.save(barbero));
    }

    @Transactional
    public void deleteBarbero(Long id) {
        Barbero barbero = barberoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barbero no encontrado con ID: " + id));
        barbero.setActivo(false);
        barberoRepository.save(barbero);
    }

    private BarberoResponse mapToResponse(Barbero b) {
        Double avg = calificacionRepository.calculateAverageRatingForBarbero(b.getId());
        Long count = calificacionRepository.countRatingsForBarbero(b.getId());
        return BarberoResponse.fromEntity(b, avg, count);
    }
}
