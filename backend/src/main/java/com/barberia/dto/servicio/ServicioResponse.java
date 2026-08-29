package com.barberia.dto.servicio;

import com.barberia.model.entity.Servicio;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicioResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer duracionMin;
    private String imagenUrl;
    private Boolean activo;

    public static ServicioResponse fromEntity(Servicio s) {
        return ServicioResponse.builder()
                .id(s.getId())
                .nombre(s.getNombre())
                .descripcion(s.getDescripcion())
                .precio(s.getPrecio())
                .duracionMin(s.getDuracionMin())
                .imagenUrl(s.getImagenUrl())
                .activo(s.getActivo())
                .build();
    }
}
