package com.example.demo.service.ingestion;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

@Service
public class TikaParsingService {

    private static final long MAX_FILE_SIZE_BYTES =
            50L * 1024L * 1024L;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "html", "htm", "md", "docx", "txt");

    private final Tika tika = new Tika();

    public String parse(MultipartFile file)
            throws IOException, TikaException {

        validate(file);

        try (InputStream inputStream = file.getInputStream()) {
            String parsedText = tika.parseToString(inputStream);

            if (parsedText == null || parsedText.isBlank()) {
                throw new IllegalArgumentException(
                        "Document does not contain readable text");
            }

            return parsedText.trim();
        }
    }

    public String parse(Path filePath)
            throws IOException, TikaException {

        validate(filePath);

        try (InputStream inputStream = Files.newInputStream(filePath)) {
            String parsedText = tika.parseToString(inputStream);

            if (parsedText == null || parsedText.isBlank()) {
                throw new IllegalArgumentException(
                        "Document does not contain readable text");
            }

            return parsedText.trim();
        }
    }

    private void validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException(
                    "File size must be less than 50 MB");
        }

        String filename = file.getOriginalFilename();
        String extension = getExtension(filename);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Only PDF, HTML, Markdown, DOCX, and TXT files are supported");
        }
    }

    private String getExtension(String filename) {

        if (filename == null || !filename.contains(".")) {
            return "";
        }

        return filename.substring(filename.lastIndexOf('.') + 1)
                .toLowerCase();
    }

    private void validate(Path filePath) throws IOException {

        if (filePath == null || !Files.exists(filePath)) {
            throw new IllegalArgumentException("File is required");
        }

        if (Files.size(filePath) > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException(
                    "File size must be less than 50 MB");
        }

        String extension = getExtension(
                filePath.getFileName().toString());

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Only PDF, HTML, Markdown, DOCX, and TXT files are supported");
        }
    }
}
