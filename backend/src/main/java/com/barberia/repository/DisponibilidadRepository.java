package com.barberia.repository;

import com.barberia.model.entity.Disponibilidad;
import com.barberia.model.enums.EstadoDisponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Long> {

    List<Disponibilidad> findByBarberoIdAndFecha(Long barberoId, LocalDate fecha);

    List<Disponibilidad> findByBarberoIdAndFechaGreaterThanEqual(Long barberoId, LocalDate fecha);

    List<Disponibilidad> findByBarberoIdAndFechaAndEstado(Long barberoId, LocalDate fecha, EstadoDisponibilidad estado);

    @Query("SELECT d FROM Disponibilidad d WHERE d.barbero.id = :barberoId AND d.fecha = :fecha AND d.estado = 'DISPONIBLE' ORDER BY d.horaInicio ASC")
    List<Disponibilidad> findAvailableSlots(@Param("barberoId") Long barberoId, @Param("fecha") LocalDate fecha);

    @Query("SELECT COUNT(d) > 0 FROM Disponibilidad d " +
           "WHERE d.barbero.id = :barberoId AND d.fecha = :fecha " +
           "AND (:horaInicio < d.horaFin AND :horaFin > d.horaInicio)")
    boolean existsOverlappingSlot(
            @Param("barberoId") Long barberoId,
            @Param("fecha") LocalDate fecha,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );
}
