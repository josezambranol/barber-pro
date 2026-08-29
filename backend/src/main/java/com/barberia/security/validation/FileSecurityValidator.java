package com.barberia.security.validation;

import com.barberia.exception.BadRequestException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

@Component
public class FileSecurityValidator {

    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB

    private static final List<String> ALLOWED_MIME_TYPES = List.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    // Firmas de Magic Bytes
    // JPEG: FF D8 FF
    // PNG: 89 50 4E 47
    // WEBP: RIFF....WEBP (52 49 46 46 .... 57 45 42 50)
    private static final byte[] JPEG_MAGIC = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_MAGIC = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};
    private static final byte[] RIFF_MAGIC = new byte[]{0x52, 0x49, 0x46, 0x46};

    public void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("El archivo de imagen no puede estar vacío");
        }

        // 1. Validar Tamaño
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("El tamaño del archivo excede el límite máximo permitido de 5MB");
        }

        // 2. Validar MIME Type declarado
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Formato no permitido. Solo se aceptan imágenes JPEG, PNG o WEBP");
        }

        // 3. Validar Magic Bytes reales del flujo binario (previene suplantación de extensión)
        try (InputStream inputStream = file.getInputStream()) {
            byte[] headerBytes = new byte[12];
            int bytesRead = inputStream.read(headerBytes);

            if (bytesRead < 4) {
                throw new BadRequestException("El archivo está corrupto o es demasiado pequeño para ser una imagen válida");
            }

            boolean isValid = isJpeg(headerBytes) || isPng(headerBytes) || isWebp(headerBytes);
            if (!isValid) {
                throw new BadRequestException("Contenido de archivo malicioso o inválido: los bytes de cabecera no coinciden con una imagen real.");
            }
        } catch (IOException e) {
            throw new BadRequestException("Error al inspeccionar el archivo de imagen: " + e.getMessage());
        }
    }

    private boolean isJpeg(byte[] header) {
        return header[0] == JPEG_MAGIC[0] &&
               header[1] == JPEG_MAGIC[1] &&
               header[2] == JPEG_MAGIC[2];
    }

    private boolean isPng(byte[] header) {
        return header[0] == PNG_MAGIC[0] &&
               header[1] == PNG_MAGIC[1] &&
               header[2] == PNG_MAGIC[2] &&
               header[3] == PNG_MAGIC[3];
    }

    private boolean isWebp(byte[] header) {
        if (header.length < 12) return false;
        boolean riff = header[0] == RIFF_MAGIC[0] && header[1] == RIFF_MAGIC[1] &&
                       header[2] == RIFF_MAGIC[2] && header[3] == RIFF_MAGIC[3];
        boolean webp = header[8] == 0x57 && header[9] == 0x45 && header[10] == 0x42 && header[11] == 0x50;
        return riff && webp;
    }
}
