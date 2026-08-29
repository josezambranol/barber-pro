package com.barberia.dto.cita;

import com.barberia.model.entity.Cita;
import com.barberia.model.enums.EstadoCita;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitaResponse {

    private Long id;
    private String tokenGestion;
    private String nombreCliente;
    private String emailCliente;
    private String telefonoCliente;

    private Long barberoId;
    private String barberoNombre;
    private String barberoEspecialidad;

    private Long servicioId;
    private String servicioNombre;
    private BigDecimal servicioPrecio;
    private Integer servicioDuracionMin;

    private LocalDate fecha;
    private LocalTime hora;
    private EstadoCita estado;
    private String notasCliente;
    private String motivoCancelacion;
    private String canceladoPor;

    private String gestionUrl;
    private String whatsappConfirmationLink;
    private boolean calificada;

    private ZonedDateTime createdAt;

    public static CitaResponse fromEntity(Cita c, boolean calificada, String baseUrl) {
        String base = (baseUrl != null && !baseUrl.isBlank()) ? baseUrl : "http://localhost:5500";
        String gestionLink = base + "/cita.html?token=" + c.getTokenGestion();

        String barberoName = c.getBarbero() != null && c.getBarbero().getUser() != null
                ? c.getBarbero().getUser().getNombre() : "Barbero";

        String servicioName = c.getServicio() != null ? c.getServicio().getNombre() : "Servicio";

        String phoneClean = c.getTelefonoCliente() != null ? c.getTelefonoCliente().replaceAll("[^0-9]", "") : "";

        String whatsappMsg = "¡Hola " + c.getNombreCliente() + "! Tu cita para *" + servicioName + "* con *" + barberoName
                + "* el día *" + c.getFecha() + "* a las *" + c.getHora().toString().substring(0, 5) + " hrs* ha sido reservada.\n\n"
                + "Puedes consultar el estado o cancelarla en este link seguro:\n" + gestionLink;

        String whatsappUrl = phoneClean.isBlank() ? ""
                : "https://wa.me/" + phoneClean + "?text=" + URLEncoder.encode(whatsappMsg, StandardCharsets.UTF_8);

        return CitaResponse.builder()
                .id(c.getId())
                .tokenGestion(c.getTokenGestion())
                .nombreCliente(c.getNombreCliente())
                .emailCliente(c.getEmailCliente())
                .telefonoCliente(c.getTelefonoCliente())
                .barberoId(c.getBarbero() != null ? c.getBarbero().getId() : null)
                .barberoNombre(barberoName)
                .barberoEspecialidad(c.getBarbero() != null ? c.getBarbero().getEspecialidad() : "")
                .servicioId(c.getServicio() != null ? c.getServicio().getId() : null)
                .servicioNombre(servicioName)
                .servicioPrecio(c.getServicio() != null ? c.getServicio().getPrecio() : BigDecimal.ZERO)
                .servicioDuracionMin(c.getServicio() != null ? c.getServicio().getDuracionMin() : 0)
                .fecha(c.getFecha())
                .hora(c.getHora())
                .estado(c.getEstado())
                .notasCliente(c.getNotasCliente())
                .motivoCancelacion(c.getMotivoCancelacion())
                .canceladoPor(c.getCanceladoPor())
                .gestionUrl(gestionLink)
                .whatsappConfirmationLink(whatsappUrl)
                .calificada(calificada)
                .createdAt(c.getCreatedAt())
                .build();
    }
}
