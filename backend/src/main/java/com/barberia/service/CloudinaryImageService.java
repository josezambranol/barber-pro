package com.barberia.service;

import com.barberia.exception.BadRequestException;
import com.barberia.security.validation.FileSecurityValidator;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryImageService {

    private final Cloudinary cloudinary;
    private final FileSecurityValidator fileValidator;

    @Value("${app.cloudinary.folder:barberia_uploads}")
    private String folder;

    @Value("${app.cloudinary.cloud-name:demo-barberia}")
    private String cloudName;

    /**
     * Sube una imagen de manera segura a Cloudinary tras validar sus Magic Bytes y MIME type.
     * Retorna la URL segura HTTPS.
     */
    public String uploadImage(MultipartFile file) {
        // 1. Validación estricta de seguridad (tamaño, tipo MIME, Magic Bytes)
        fileValidator.validateImageFile(file);

        // Si estamos en modo demo/local sin credenciales reales de Cloudinary
        if ("demo-barberia".equals(cloudName) || cloudName == null || cloudName.isBlank()) {
            log.info("Cloudinary en modo demo/simulación. Generando URL segura de demostración.");
            return "https://images.unsplash.com/photo-1503951914875-452162b0f3f1?auto=format&fit=crop&w=600&q=80";
        }

        try {
            String publicId = folder + "/" + UUID.randomUUID();
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "public_id", publicId,
                    "overwrite", true,
                    "resource_type", "image"
            ));

            String secureUrl = (String) uploadResult.get("secure_url");
            log.info("Imagen subida con éxito a Cloudinary: {}", secureUrl);
            return secureUrl;
        } catch (IOException e) {
            log.error("Fallo al subir imagen a Cloudinary: {}", e.getMessage());
            throw new BadRequestException("Error al procesar y almacenar la imagen en el servidor en la nube");
        }
    }
}
