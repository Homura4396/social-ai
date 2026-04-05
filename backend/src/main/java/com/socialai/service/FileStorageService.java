package com.socialai.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostConstruct
    public void init() throws IOException {
        Path path = Paths.get(uploadDir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }

    /**
     * Save file to disk and return the public URL path, e.g. /files/uuid_original.jpg
     */
    public String store(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename() != null
                ? file.getOriginalFilename()
                : "upload";

        // Sanitize and prepend UUID to avoid collisions
        String safeFilename = UUID.randomUUID() + "_"
                + originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path destination = uploadPath.resolve(safeFilename).normalize();

        // Security: ensure destination stays within upload directory
        if (!destination.startsWith(uploadPath)) {
            throw new IOException("Stored file path is outside of the upload directory.");
        }

        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        // Return the public URL prefix (served by WebConfig)
        return "/files/" + safeFilename;
    }

    /**
     * Delete a file given its public URL (/files/filename)
     */
    public void delete(String fileUrl) throws IOException {
        String filename = fileUrl.replace("/files/", "");
        Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
        Files.deleteIfExists(filePath);
    }
}