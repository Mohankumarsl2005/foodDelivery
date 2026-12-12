package com.fooddelivery.infrastructure.storage;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Stores uploaded files on the local filesystem under a configurable
 * base directory. Suitable for development and single-node deployments.
 */
@Component
public class LocalStorageService implements FileStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp", "gif");

    @Value("${app.storage.local.base-path:uploads}")
    private String basePath;

    @PostConstruct
    void createBaseDirectory() throws IOException {
        Files.createDirectories(Paths.get(basePath));
    }

    @Override
    public String store(MultipartFile file, String subdirectory) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File exceeds the 5 MB limit");
        }

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "";

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Allowed file types: " + ALLOWED_EXTENSIONS);
        }

        try {
            Path directory = Paths.get(basePath, subdirectory);
            Files.createDirectories(directory);

            String fileName = UUID.randomUUID() + "." + extension;
            Path target = directory.resolve(fileName).normalize();

            if (!target.startsWith(Paths.get(basePath))) {
                throw new IllegalArgumentException("Invalid storage path");
            }

            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

            return subdirectory + "/" + fileName;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not store file", ex);
        }
    }

    @Override
    public void delete(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(basePath).resolve(relativePath).normalize());
        } catch (IOException ex) {
            // deleting a missing or unreadable file must not break the caller
        }
    }
}
