package com.nulvora.nulvora.upload.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class MediaStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/jpg"
    );

    private final Path uploadDirectory = Paths.get("./uploads")
            .toAbsolutePath()
            .normalize();



    public String upload(MultipartFile file) {

        validateFile(file);

        try {
            Files.createDirectories(uploadDirectory);

            String extension = StringUtils.getFilenameExtension(
                    file.getOriginalFilename()
            );

            String filename = UUID.randomUUID() + "." + extension;

            Path destination = uploadDirectory.resolve(filename);

            file.transferTo(destination);

            return "/uploads/" + filename;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar arquivo", e);
        }
    }
    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo vazio");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Arquivo excede 5 MB");
        }

        try {
            Tika tika = new Tika();

            String detectedType = tika.detect(file.getBytes());

            if (!ALLOWED_TYPES.contains(detectedType)) {
                throw new IllegalArgumentException(
                        "Formato de arquivo não permitido"
                );
            }

        } catch (IOException e) {
            throw new RuntimeException("Erro ao verificar arquivo", e);
        }
    }

}
