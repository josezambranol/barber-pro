package com.barberia.service;

import com.barberia.dto.auth.AuthResponse;
import com.barberia.dto.auth.LoginRequest;
import com.barberia.dto.auth.RegisterRequest;
import com.barberia.dto.auth.TokenRefreshRequest;
import com.barberia.exception.BadRequestException;
import com.barberia.exception.UnauthorizedException;
import com.barberia.model.entity.RefreshToken;
import com.barberia.model.entity.User;
import com.barberia.model.enums.AuditEventType;
import com.barberia.model.enums.Role;
import com.barberia.repository.RefreshTokenRepository;
import com.barberia.repository.UserRepository;
import com.barberia.security.jwt.JwtTokenProvider;
import com.barberia.security.userdetails.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditService auditService;

    @Value("${app.jwt.access-token-expiration-ms:900000}")
    private long accessTokenExpirationMs;

    @Value("${app.jwt.refresh-token-expiration-ms:604800000}")
    private long refreshTokenExpirationMs;

    @Transactional
    public AuthResponse registerInternalUser(RegisterRequest request, Role role, HttpServletRequest httpRequest) {
        String email = request.getEmail().toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("El correo electrónico ya se encuentra registrado en el sistema");
        }

        User user = User.builder()
                .nombre(request.getNombre().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .telefono(request.getTelefono() != null ? request.getTelefono().trim() : null)
                .rol(role != null ? role : Role.BARBERO)
                .activo(true)
                .build();

        user = userRepository.save(user);

        CustomUserDetails userDetails = CustomUserDetails.build(user);
        String accessToken = jwtTokenProvider.generateAccessTokenFromUserDetails(userDetails);
        RefreshToken refreshToken = createRefreshToken(user);

        auditService.logSecurityEvent(
                AuditEventType.DATA_MODIFIED,
                email,
                "USUARIOS_INTERNOS",
                "Creación de cuenta de personal interno con rol: " + user.getRol().name(),
                getClientIp(httpRequest),
                httpRequest.getHeader("User-Agent")
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMs / 1000)
                .userId(user.getId())
                .nombre(user.getNombre())
                .email(user.getEmail())
                .rol(user.getRol().name())
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String email = request.getEmail().toLowerCase().trim();
        String clientIp = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword())
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userRepository.findById(userDetails.getId())
                    .orElseThrow(() -> new UnauthorizedException("Usuario no encontrado"));

            if (!user.getActivo()) {
                auditService.logSecurityEvent(
                        AuditEventType.UNAUTHORIZED_ACCESS,
                        email,
                        "AUTH/LOGIN",
                        "Intento de acceso con cuenta interna inactiva o bloqueada",
                        clientIp,
                        userAgent
                );
                throw new UnauthorizedException("La cuenta está inactiva. Contacte al administrador.");
            }

            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            RefreshToken refreshToken = createRefreshToken(user);

            // Registrar auditoría de login exitoso
            auditService.logSecurityEvent(
                    AuditEventType.LOGIN_SUCCESS,
                    email,
                    "AUTH/LOGIN",
                    "Inicio de sesión exitoso de personal (" + user.getRol().name() + ")",
                    clientIp,
                    userAgent
            );

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .tokenType("Bearer")
                    .expiresIn(accessTokenExpirationMs / 1000)
                    .userId(user.getId())
                    .nombre(user.getNombre())
                    .email(user.getEmail())
                    .rol(user.getRol().name())
                    .build();

        } catch (BadCredentialsException ex) {
            // AUDITORÍA DE SEGURIDAD OBLIGATORIA: Registro de intentos fallidos de login (Admin / Barbero)
            auditService.logSecurityEvent(
                    AuditEventType.LOGIN_FAILED,
                    email,
                    "AUTH/LOGIN",
                    "Intento de login fallido: credenciales incorrectas para usuario interno",
                    clientIp,
                    userAgent
            );
            throw new BadCredentialsException("Credenciales incorrectas: email o contraseña inválidos");
        }
    }

    @Transactional
    public AuthResponse refreshToken(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        RefreshToken refreshToken = refreshTokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh token no encontrado o inválido"));

        if (refreshToken.getRevoked()) {
            throw new UnauthorizedException("El refresh token ha sido revocado");
        }

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new UnauthorizedException("El refresh token ha expirado. Inicie sesión nuevamente.");
        }

        User user = refreshToken.getUser();
        CustomUserDetails userDetails = CustomUserDetails.build(user);
        String newAccessToken = jwtTokenProvider.generateAccessTokenFromUserDetails(userDetails);

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        RefreshToken newRefreshToken = createRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMs / 1000)
                .userId(user.getId())
                .nombre(user.getNombre())
                .email(user.getEmail())
                .rol(user.getRol().name())
                .build();
    }

    @Transactional
    public void logout(String refreshTokenStr) {
        refreshTokenRepository.findByToken(refreshTokenStr)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
    }

    private RefreshToken createRefreshToken(User user) {
        refreshTokenRepository.revokeAllUserTokens(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", ""))
                .expiryDate(Instant.now().plusMillis(refreshTokenExpirationMs))
                .revoked(false)
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return "UNKNOWN";
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
