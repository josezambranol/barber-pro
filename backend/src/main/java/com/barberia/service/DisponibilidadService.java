package com.barberia.service;

import com.barberia.dto.disponibilidad.DisponibilidadRequest;
import com.barberia.dto.disponibilidad.DisponibilidadResponse;
import com.barberia.exception.BadRequestException;
import com.barberia.exception.ResourceNotFoundException;
import com.barberia.exception.UnauthorizedException;
import com.barberia.model.entity.Barbero;
import com.barberia.model.entity.Disponibilidad;
import com.barberia.model.enums.EstadoDisponibilidad;
import com.barberia.repository.DisponibilidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DisponibilidadService {

    private final DisponibilidadRepository disponibilidadRepository;
    private final BarberoService barberoService;

    @Transactional(readOnly = true)
    public List<DisponibilidadResponse> getAvailableSlotsPublic(Long barberoId, LocalDate fecha) {
        return disponibilidadRepository.findAvailableSlots(barberoId, fecha).stream()
                .map(DisponibilidadResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DisponibilidadResponse> getDisponibilidadByBarberoAndFecha(Long barberoId, LocalDate fecha) {
        return disponibilidadRepository.findByBarberoIdAndFecha(barberoId, fecha).stream()
                .map(DisponibilidadResponse::fromEntity)
                .toList();
    }

    @Transactional
    public DisponibilidadResponse createDisponibilidad(Long barberoId, DisponibilidadRequest request, Long authUserId, boolean isAdmin) {
        Barbero barbero = barberoService.getEntityById(barberoId);

        // Validar que el barbero autenticado solo pueda gestionar sus propios horarios (RBAC granular)
        if (!isAdmin && (barbero.getUser() == null || !barbero.getUser().getId().equals(authUserId))) {
            throw new UnauthorizedException("No tiene permisos para modificar la disponibilidad de otro barbero");
        }

        if (!request.getHoraFin().isAfter(request.getHoraInicio())) {
            throw new BadRequestException("La hora de fin debe ser posterior a la hora de inicio");
        }

        boolean existsOverlap = disponibilidadRepository.existsOverlappingSlot(
                barberoId, request.getFecha(), request.getHoraInicio(), request.getHoraFin());

        if (existsOverlap) {
            throw new BadRequestException("Ya existe una franja horaria configurada que se solapa con el intervalo seleccionado");
        }

        Disponibilidad disp = Disponibilidad.builder()
                .barbero(barbero)
                .fecha(request.getFecha())
                .horaInicio(request.getHoraInicio())
                .horaFin(request.getHoraFin())
                .estado(request.getEstado() != null ? request.getEstado() : EstadoDisponibilidad.DISPONIBLE)
                .build();

        return DisponibilidadResponse.fromEntity(disponibilidadRepository.save(disp));
    }

    @Transactional
    public DisponibilidadResponse bloquearFranja(Long barberoId, LocalDate fecha, LocalTime inicio, LocalTime fin, Long authUserId, boolean isAdmin) {
        Barbero barbero = barberoService.getEntityById(barberoId);

        if (!isAdmin && (barbero.getUser() == null || !barbero.getUser().getId().equals(authUserId))) {
            throw new UnauthorizedException("No tiene permisos para bloquear horarios de otro barbero");
        }

        Disponibilidad disp = Disponibilidad.builder()
                .barbero(barbero)
                .fecha(fecha)
                .horaInicio(inicio)
                .horaFin(fin)
                .estado(EstadoDisponibilidad.BLOQUEADO)
                .build();

        return DisponibilidadResponse.fromEntity(disponibilidadRepository.save(disp));
    }

    @Transactional
    public void deleteDisponibilidad(Long id, Long authUserId, boolean isAdmin) {
        Disponibilidad disp = disponibilidadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Franja de disponibilidad no encontrada"));

        if (!isAdmin && (disp.getBarbero().getUser() == null || !disp.getBarbero().getUser().getId().equals(authUserId))) {
            throw new UnauthorizedException("No tiene permisos para eliminar esta franja de horario");
        }

        disponibilidadRepository.delete(disp);
    }
}
