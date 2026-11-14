package com.barberia.security;

import com.barberia.exception.BadRequestException;
import com.barberia.model.entity.User;
import com.barberia.model.enums.Role;
import com.barberia.security.jwt.JwtTokenProvider;
import com.barberia.security.userdetails.CustomUserDetails;
import com.barberia.security.validation.FileSecurityValidator;
import com.barberia.security.validation.XssSanitizer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAndValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private XssSanitizer xssSanitizer;

    @Autowired
    private FileSecurityValidator fileSecurityValidator;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void xssSanitizerStripsScriptTags() {
        String dirty = "<script>alert('xss')</script>Excelente corte <b>recomendado</b>";
        String clean = xssSanitizer.sanitize(dirty);
        assertFalse(clean.contains("<script>"));
        assertFalse(clean.contains("<b>"));
        assertTrue(clean.contains("Excelente corte"));
    }

    @Test
    void fileValidatorAcceptsValidPngMagicBytesAndRejectsSpoofedFile() {
        byte[] validPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D};
        MockMultipartFile pngFile = new MockMultipartFile("file", "foto.png", "image/png", validPng);
        assertDoesNotThrow(() -> fileSecurityValidator.validateImageFile(pngFile));

        byte[] fakeExecutable = "MZfake-executable-payload".getBytes();
        MockMultipartFile spoofed = new MockMultipartFile("file", "evil.png", "image/png", fakeExecutable);
        assertThrows(BadRequestException.class, () -> fileSecurityValidator.validateImageFile(spoofed));
    }

    @Test
    void jwtTokenProviderGeneratesAndValidatesTokenWithRole() {
        User admin = User.builder()
                .id(1L)
                .nombre("Admin Test")
                .email("admin@barberia.com")
                .passwordHash("hashed")
                .rol(Role.ADMIN)
                .activo(true)
                .build();

        CustomUserDetails details = CustomUserDetails.build(admin);
        String token = jwtTokenProvider.generateAccessTokenFromUserDetails(details);

        assertTrue(jwtTokenProvider.validateToken(token));
        assertEquals("admin@barberia.com", jwtTokenProvider.getUsernameFromToken(token));
        assertEquals("ADMIN", jwtTokenProvider.getRoleFromToken(token));
    }

    @Test
    void publicCatalogIsAccessibleAndAdminRequiresAuth() throws Exception {
        mockMvc.perform(get("/api/v1/servicios"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/audit-logs"))
                .andExpect(status().isUnauthorized());
    }
}
