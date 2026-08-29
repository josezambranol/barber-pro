package com.barberia.repository;

import com.barberia.model.entity.Cita;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    @Query("SELECT c FROM Cita c " +
           "JOIN FETCH c.barbero b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH c.servicio " +
           "WHERE c.tokenGestion = :tokenGestion")
    Optional<Cita> findByTokenGestionWithDetails(@Param("tokenGestion") String tokenGestion);

    @Query("SELECT c FROM Cita c " +
           "JOIN FETCH c.barbero b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH c.servicio " +
           "WHERE c.id = :id")
    Optional<Cita> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT c FROM Cita c " +
           "JOIN FETCH c.barbero b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH c.servicio " +
           "WHERE c.barbero.id = :barberoId " +
           "AND c.fecha = :fecha " +
           "ORDER BY c.hora ASC")
    List<Cita> findByBarberoIdAndFecha(@Param("barberoId") Long barberoId, @Param("fecha") LocalDate fecha);

    @Query("SELECT c FROM Cita c " +
           "JOIN FETCH c.barbero b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH c.servicio " +
           "WHERE c.barbero.id = :barberoId " +
           "AND c.fecha BETWEEN :startDate AND :endDate " +
           "ORDER BY c.fecha ASC, c.hora ASC")
    List<Cita> findByBarberoIdAndFechaBetween(
            @Param("barberoId") Long barberoId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("SELECT COUNT(c) > 0 FROM Cita c " +
           "WHERE c.barbero.id = :barberoId " +
           "AND c.fecha = :fecha " +
           "AND c.hora = :hora " +
           "AND c.estado != 'CANCELADA'")
    boolean existsActiveCitaForBarberoAndDateTime(
            @Param("barberoId") Long barberoId,
            @Param("fecha") LocalDate fecha,
            @Param("hora") LocalTime hora
    );

    @Query("SELECT COUNT(c) FROM Cita c " +
           "WHERE c.telefonoCliente = :telefono " +
           "AND c.createdAt >= :since")
    long countCitasByTelefonoClienteSince(
            @Param("telefono") String telefono,
            @Param("since") ZonedDateTime since
    );

    @Query("SELECT c FROM Cita c " +
           "JOIN FETCH c.barbero b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH c.servicio " +
           "ORDER BY c.fecha DESC, c.hora DESC")
    Page<Cita> findAllWithDetails(Pageable pageable);
}
