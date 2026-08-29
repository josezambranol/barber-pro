package com.barberia.controller;

import com.barberia.dto.common.ApiResponse;
import com.barberia.service.CloudinaryImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/upload")
@RequiredArgsConstructor
@Tag(name = "Carga de Imágenes", description = "Subida segura de imágenes a Cloudinary con validación binaria de Magic Bytes")
public class UploadController {

    private final CloudinaryImageService cloudinaryImageService;

    @PostMapping(value = "/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'BARBERO')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(summary = "Subir imagen validando tamaño, MIME Type y Magic Bytes de cabecera binaria (Requiere ADMIN o BARBERO)")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = cloudinaryImageService.uploadImage(file);
        return ResponseEntity.ok(ApiResponse.ok("Imagen validada y almacenada correctamente", Map.of("url", imageUrl)));
    }
}
