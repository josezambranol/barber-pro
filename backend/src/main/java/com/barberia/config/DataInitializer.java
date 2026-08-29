package com.barberia.config;

import com.barberia.model.entity.Barbero;
import com.barberia.model.entity.Disponibilidad;
import com.barberia.model.entity.Servicio;
import com.barberia.model.entity.User;
import com.barberia.model.enums.EstadoDisponibilidad;
import com.barberia.model.enums.Role;
import com.barberia.repository.BarberoRepository;
import com.barberia.repository.DisponibilidadRepository;
import com.barberia.repository.ServicioRepository;
import com.barberia.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        log.info("Inicializando datos semilla por defecto para Barbería Segura...");

        // 1. Usuarios Staff (Admin y Barberos)
        String defaultPasswordHash = passwordEncoder.encode("Admin123!");

        User admin = User.builder()
                .nombre("Administrador General")
                .email("admin@barberia.com")
                .passwordHash(defaultPasswordHash)
                .telefono("+573001112233")
                .rol(Role.ADMIN)
                .activo(true)
                .build();
        userRepository.save(admin);

        User barberoUser1 = User.builder()
                .nombre("Carlos Mendoza")
                .email("carlos.barbero@barberia.com")
                .passwordHash(defaultPasswordHash)
                .telefono("+573002223344")
                .rol(Role.BARBERO)
                .activo(true)
                .build();
        userRepository.save(barberoUser1);

        User barberoUser2 = User.builder()
                .nombre("Mateo Gómez")
                .email("mateo.barbero@barberia.com")
                .passwordHash(defaultPasswordHash)
                .telefono("+573003334455")
                .rol(Role.BARBERO)
                .activo(true)
                .build();
        userRepository.save(barberoUser2);

        // 2. Perfiles de Barbero
        Barbero b1 = Barbero.builder()
                .user(barberoUser1)
                .especialidad("Fade Clásico, Degradados y Perfilado de Barba")
                .biografia("Más de 8 años de experiencia en barbería tradicional y cortes modernos.")
                .fotoUrl("https://images.unsplash.com/photo-1503951914875-452162b0f3f1?auto=format&fit=crop&w=600&q=80")
                .activo(true)
                .build();
        barberoRepository.save(b1);

        Barbero b2 = Barbero.builder()
                .user(barberoUser2)
                .especialidad("Diseño de Barba, Afeitado a Navaja y Texturizado")
                .biografia("Especialista en cuidado capilar masculino y perfilado con toalla caliente.")
                .fotoUrl("https://images.unsplash.com/photo-1622286342621-4bd786c2447c?auto=format&fit=crop&w=600&q=80")
                .activo(true)
                .build();
        barberoRepository.save(b2);

        // 3. Catálogo de Servicios
        Servicio s1 = Servicio.builder()
                .nombre("Corte Clásico & Fade")
                .descripcion("Corte de cabello personalizado con técnica de tijera o máquina, lavado y acabado con cera premium.")
                .precio(new BigDecimal("25000.00"))
                .duracionMin(30)
                .imagenUrl("https://images.unsplash.com/photo-1599351431202-1e0f0137899a?auto=format&fit=crop&w=600&q=80")
                .activo(true)
                .build();
        servicioRepository.save(s1);

        Servicio s2 = Servicio.builder()
                .nombre("Perfilado y Cuidado de Barba")
                .descripcion("Alineación precisa a navaja, tratamiento hidratante y aceites esenciales con toalla caliente.")
                .precio(new BigDecimal("18000.00"))
                .duracionMin(25)
                .imagenUrl("https://images.unsplash.com/photo-1517832606299-7ae9b720a186?auto=format&fit=crop&w=600&q=80")
                .activo(true)
                .build();
        servicioRepository.save(s2);

        Servicio s3 = Servicio.builder()
                .nombre("Combo Ejecutivo (Corte + Barba + Spa)")
                .descripcion("Experiencia completa: corte premium, perfilado de barba, mascarilla facial purificante y bebida de cortesía.")
                .precio(new BigDecimal("40000.00"))
                .duracionMin(50)
                .imagenUrl("https://images.unsplash.com/photo-1503951914875-452162b0f3f1?auto=format&fit=crop&w=600&q=80")
                .activo(true)
                .build();
        servicioRepository.save(s3);

        // 4. Franjas de Disponibilidad
        LocalDate today = LocalDate.now();
        for (int dayOffset = 0; dayOffset <= 7; dayOffset++) {
            LocalDate date = today.plusDays(dayOffset);
            LocalTime[] times = new LocalTime[]{
                    LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0),
                    LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0), LocalTime.of(17, 0)
            };

            for (LocalTime t : times) {
                disponibilidadRepository.save(Disponibilidad.builder()
                        .barbero(b1)
                        .fecha(date)
                        .horaInicio(t)
                        .horaFin(t.plusHours(1))
                        .estado(EstadoDisponibilidad.DISPONIBLE)
                        .build());

                disponibilidadRepository.save(Disponibilidad.builder()
                        .barbero(b2)
                        .fecha(date)
                        .horaInicio(t)
                        .horaFin(t.plusHours(1))
                        .estado(EstadoDisponibilidad.DISPONIBLE)
                        .build());
            }
        }

        log.info("Datos semilla cargados exitosamente (Admin: admin@barberia.com / Clave: Admin123!)");
    }
}
