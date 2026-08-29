package com.barberia.service;

import com.barberia.dto.servicio.ServicioRequest;
import com.barberia.dto.servicio.ServicioResponse;
import com.barberia.exception.BadRequestException;
import com.barberia.exception.ResourceNotFoundException;
import com.barberia.model.entity.Servicio;
import com.barberia.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicioService {

    private final ServicioRepository servicioRepository;

    @Transactional(readOnly = true)
    public List<ServicioResponse> getAllActiveServicios() {
        return servicioRepository.findByActivoTrue().stream()
                .map(ServicioResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicioResponse> getAllServiciosAdmin() {
        return servicioRepository.findAll().stream()
                .map(ServicioResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServicioResponse getServicioById(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado con ID: " + id));
        return ServicioResponse.fromEntity(servicio);
    }

    @Transactional
    public ServicioResponse createServicio(ServicioRequest request) {
        if (servicioRepository.existsByNombreIgnoreCase(request.getNombre().trim())) {
            throw new BadRequestException("Ya existe un servicio con el nombre: " + request.getNombre());
        }

        Servicio servicio = Servicio.builder()
                .nombre(request.getNombre().trim())
                .descripcion(request.getDescripcion() != null ? request.getDescripcion().trim() : null)
                .precio(request.getPrecio())
                .duracionMin(request.getDuracionMin())
                .imagenUrl(request.getImagenUrl())
                .activo(true)
                .build();

        return ServicioResponse.fromEntity(servicioRepository.save(servicio));
    }

    @Transactional
    public ServicioResponse updateServicio(Long id, ServicioRequest request) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado con ID: " + id));

        servicio.setNombre(request.getNombre().trim());
        servicio.setDescripcion(request.getDescripcion() != null ? request.getDescripcion().trim() : null);
        servicio.setPrecio(request.getPrecio());
        servicio.setDuracionMin(request.getDuracionMin());
        if (request.getImagenUrl() != null && !request.getImagenUrl().isBlank()) {
            servicio.setImagenUrl(request.getImagenUrl());
        }

        return ServicioResponse.fromEntity(servicioRepository.save(servicio));
    }

    @Transactional
    public void deleteServicio(Long id) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado con ID: " + id));
        // Soft delete para mantener la integridad referencial histórica de citas
        servicio.setActivo(false);
        servicioRepository.save(servicio);
    }
}
