package com.barberia.service;

import com.barberia.dto.cita.*;
import com.barberia.exception.BadRequestException;
import com.barberia.exception.ResourceNotFoundException;
import com.barberia.exception.UnauthorizedException;
import com.barberia.model.entity.Barbero;
import com.barberia.model.entity.Cita;
import com.barberia.model.entity.Servicio;
import com.barberia.model.enums.AuditEventType;
import com.barberia.model.enums.EstadoCita;
import com.barberia.model.enums.Role;
import com.barberia.repository.CalificacionRepository;
import com.barberia.repository.CitaRepository;
import com.barberia.repository.ServicioRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CitaService {

    private final CitaRepository citaRepository;
    private final BarberoService barberoService;
    private final ServicioRepository servicioRepository;
    private final CalificacionRepository calificacionRepository;
    private final AuditService auditService;

    @Value("${app.frontend.base-url:http://localhost:5500}")
    private String frontendBaseUrl;

    /**
     * Reserva pública para clientes (sin cuenta ni registro previo).
     * Genera un token único e inadivinable (UUID v4) para gestión de la cita.
     */
    @Transactional
    public CitaResponse createPublicCita(PublicBookingRequest request, HttpServletRequest httpRequest) {
        Barbero barbero = barberoService.getEntityById(request.getBarberoId());
        if (!barbero.getActivo()) {
            throw new BadRequestException("El barbero seleccionado no se encuentra disponible actualmente");
        }

        Servicio servicio = servicioRepository.findById(request.getServicioId())
                .orElseThrow(() -> new ResourceNotFoundException("Servicio no encontrado con ID: " + request.getServicioId()));

        if (!servicio.getActivo()) {
            throw new BadRequestException("El servicio seleccionado no está activo");
        }

        // Anti-Spam: Límite de 5 citas en las últimas 2 horas por número de teléfono
        long recentBookings = citaRepository.countCitasByTelefonoClienteSince(
                request.getTelefonoCliente().trim(), ZonedDateTime.now().minusHours(2));
        if (recentBookings >= 5) {
            throw new BadRequestException("Has alcanzado el límite de reservas por periodo de tiempo. Por favor aguarda antes de agendar otra cita.");
        }

        // Detección de colisiones
        boolean isOccupied = citaRepository.existsActiveCitaForBarberoAndDateTime(
                barbero.getId(), request.getFecha(), request.getHora());

        if (isOccupied) {
            throw new BadRequestException("El barbero ya tiene una cita reservada para la fecha " + request.getFecha() + " a las " + request.getHora());
        }

        // Generación de Token de Acceso Único e Inadivinable (UUID v4 criptográficamente seguro)
        String tokenGestion = UUID.randomUUID().toString();

        Cita cita = Cita.builder()
                .tokenGestion(tokenGestion)
                .nombreCliente(request.getNombreCliente().trim())
                .emailCliente(request.getEmailCliente() != null && !request.getEmailCliente().isBlank() ? request.getEmailCliente().trim().toLowerCase() : null)
                .telefonoCliente(request.getTelefonoCliente().trim())
                .barbero(barbero)
                .servicio(servicio)
                .fecha(request.getFecha())
                .hora(request.getHora())
                .estado(EstadoCita.PENDIENTE)
                .notasCliente(request.getNotasCliente() != null ? request.getNotasCliente().trim() : null)
                .build();

        Cita saved = citaRepository.save(cita);

        log.info("Cita pública agendada ID: {} con Token de Gestión para cliente: {}", saved.getId(), saved.getNombreCliente());

        return CitaResponse.fromEntity(saved, false, frontendBaseUrl);
    }

    /**
     * Consulta pública de cita mediante Token Único (sin requerir login de usuario).
     */
    @Transactional(readOnly = true)
    public CitaResponse getCitaByToken(String tokenGestion) {
        Cita cita = citaRepository.findByTokenGestionWithDetails(tokenGestion)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró ninguna cita asociada al token proporcionado"));

        boolean calificada = calificacionRepository.existsByCitaId(cita.getId());
        return CitaResponse.fromEntity(cita, calificada, frontendBaseUrl);
    }

    /**
     * Cancelación de cita por parte del cliente usando su Token Único.
     */
    @Transactional
    public CitaResponse cancelarCitaByToken(String tokenGestion, CancelarCitaTokenRequest request, HttpServletRequest httpRequest) {
        Cita cita = citaRepository.findByTokenGestionWithDetails(tokenGestion)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada para el token indicado"));

        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new BadRequestException("La cita ya se encuentra cancelada");
        }
        if (cita.getEstado() == EstadoCita.COMPLETADA) {
            throw new BadRequestException("No es posible cancelar una cita que ya fue completada");
        }

        cita.setEstado(EstadoCita.CANCELADA);
        cita.setMotivoCancelacion(request.getMotivo().trim());
        cita.setCanceladoPor("CLIENTE");

        Cita saved = citaRepository.save(cita);

        // AUDITORÍA DE SEGURIDAD OBLIGATORIA: Cancelación por cliente
        String clientIp = httpRequest != null ? httpRequest.getRemoteAddr() : "UNKNOWN";
        String userAgent = httpRequest != null ? httpRequest.getHeader("User-Agent") : "UNKNOWN";

        auditService.logSecurityEvent(
                AuditEventType.APPOINTMENT_CANCELLED,
                cita.getEmailCliente() != null ? cita.getEmailCliente() : cita.getTelefonoCliente(),
                "CITAS/TOKEN:" + tokenGestion.substring(0, 8) + "...",
                String.format("Cita cancelada por el cliente [%s]. Motivo: %s | Barbero: %s | Servicio: %s",
                        cita.getNombreCliente(), request.getMotivo(), cita.getBarbero().getUser().getNombre(),
                        cita.getServicio().getNombre()),
                clientIp,
                userAgent
        );

        return CitaResponse.fromEntity(saved, false, frontendBaseUrl);
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> getCitasBarberoPorFecha(Long barberoId, LocalDate fecha) {
        return citaRepository.findByBarberoIdAndFecha(barberoId, fecha).stream()
                .map(c -> CitaResponse.fromEntity(c, calificacionRepository.existsByCitaId(c.getId()), frontendBaseUrl))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<CitaResponse> getAllCitasAdmin(Pageable pageable) {
        return citaRepository.findAllWithDetails(pageable)
                .map(c -> CitaResponse.fromEntity(c, calificacionRepository.existsByCitaId(c.getId()), frontendBaseUrl));
    }

    @Transactional
    public CitaResponse updateEstadoCita(Long citaId, UpdateEstadoCitaRequest request, Long authUserId, Role userRole, HttpServletRequest httpRequest) {
        Cita cita = citaRepository.findByIdWithDetails(citaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con ID: " + citaId));

        boolean isAssignedBarber = cita.getBarbero().getUser() != null && cita.getBarbero().getUser().getId().equals(authUserId);
        boolean isAdmin = userRole == Role.ADMIN;

        if (!isAssignedBarber && !isAdmin) {
            throw new UnauthorizedException("Solo el barbero asignado o el administrador pueden cambiar el estado de la cita");
        }

        cita.setEstado(request.getEstado());
        if (request.getEstado() == EstadoCita.CANCELADA) {
            cita.setMotivoCancelacion(request.getMotivoCancelacion() != null ? request.getMotivoCancelacion() : "Cancelado por el personal");
            cita.setCanceladoPor(userRole.name());

            // Auditoría de cancelación interna
            auditService.logSecurityEvent(
                    AuditEventType.APPOINTMENT_CANCELLED,
                    userRole.name(),
                    "CITAS/ID:" + citaId,
                    String.format("Cita cancelada por [%s] ID:%s para cliente [%s]", userRole.name(), authUserId, cita.getNombreCliente()),
                    httpRequest.getRemoteAddr(),
                    httpRequest.getHeader("User-Agent")
            );
        }

        Cita saved = citaRepository.save(cita);
        return CitaResponse.fromEntity(saved, calificacionRepository.existsByCitaId(saved.getId()), frontendBaseUrl);
    }
}
