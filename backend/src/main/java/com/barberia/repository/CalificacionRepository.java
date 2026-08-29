package com.barberia.repository;

import com.barberia.model.entity.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    @Query("SELECT c FROM Calificacion c " +
           "JOIN FETCH c.cita ci " +
           "JOIN FETCH ci.barbero b " +
           "JOIN FETCH b.user " +
           "WHERE ci.barbero.id = :barberoId " +
           "ORDER BY c.fecha DESC")
    List<Calificacion> findByBarberoIdOrderByFechaDesc(@Param("barberoId") Long barberoId);

    @Query("SELECT AVG(c.puntuacion) FROM Calificacion c JOIN c.cita ci WHERE ci.barbero.id = :barberoId")
    Double calculateAverageRatingForBarbero(@Param("barberoId") Long barberoId);

    @Query("SELECT COUNT(c) FROM Calificacion c JOIN c.cita ci WHERE ci.barbero.id = :barberoId")
    Long countRatingsForBarbero(@Param("barberoId") Long barberoId);

    boolean existsByCitaId(Long citaId);

    @Query("SELECT c FROM Calificacion c " +
           "JOIN FETCH c.cita ci " +
           "JOIN FETCH ci.barbero b " +
           "JOIN FETCH b.user " +
           "WHERE c.puntuacion >= 4 " +
           "ORDER BY c.fecha DESC")
    List<Calificacion> findFeaturedReviews();
}
