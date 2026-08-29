package com.barberia.dto.barbero;

import com.barberia.model.entity.Barbero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BarberoResponse {

    private Long id;
    private Long usuarioId;
    private String nombre;
    private String email;
    private String telefono;
    private String especialidad;
    private String biografia;
    private String fotoUrl;
    private Boolean activo;
    private Double promedioCalificacion;
    private Long totalCalificaciones;

    public static BarberoResponse fromEntity(Barbero b, Double avgRating, Long countRatings) {
        return BarberoResponse.builder()
                .id(b.getId())
                .usuarioId(b.getUser() != null ? b.getUser().getId() : null)
                .nombre(b.getUser() != null ? b.getUser().getNombre() : "")
                .email(b.getUser() != null ? b.getUser().getEmail() : "")
                .telefono(b.getUser() != null ? b.getUser().getTelefono() : "")
                .especialidad(b.getEspecialidad())
                .biografia(b.getBiografia())
                .fotoUrl(b.getFotoUrl())
                .activo(b.getActivo())
                .promedioCalificacion(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 5.0)
                .totalCalificaciones(countRatings != null ? countRatings : 0L)
                .build();
    }
}
