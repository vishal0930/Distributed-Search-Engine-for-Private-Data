package com.example.demo.service.ingestion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class LocalDocumentStorageService {

    private final Path uploadDirectory;

    public LocalDocumentStorageService(
            @Value("${app.upload-dir:target/uploads}") String uploadDir) {
        this.uploadDirectory = Path.of(uploadDir);
    }

    public String store(UUID documentId, MultipartFile file)
            throws IOException {

        Files.createDirectories(uploadDirectory);

        String filename = file.getOriginalFilename() == null
                ? documentId.toString()
                : file.getOriginalFilename();

        String extension = "";
        int dot = filename.lastIndexOf('.');

        if (dot >= 0) {
            extension = filename.substring(dot);
        }

        Path target =
                uploadDirectory.resolve(documentId + extension);

        file.transferTo(target);

        return target.toAbsolutePath().toString();
    }
}
