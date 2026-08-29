package com.barberia.repository;

import com.barberia.model.entity.Barbero;
import com.barberia.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BarberoRepository extends JpaRepository<Barbero, Long> {

    Optional<Barbero> findByUser(User user);

    Optional<Barbero> findByUserId(Long userId);

    List<Barbero> findByActivoTrue();

    @Query("SELECT b FROM Barbero b JOIN FETCH b.user u WHERE b.activo = true AND u.activo = true")
    List<Barbero> findAllActiveWithUser();

    @Query("SELECT b FROM Barbero b JOIN FETCH b.user WHERE b.id = :id")
    Optional<Barbero> findByIdWithUser(@Param("id") Long id);
}
