package com.growup.backend.service;

import com.growup.backend.dto.FileUploadResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FileService {

    private final SpacesService spacesService;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public FileService(SpacesService spacesService) {
        this.spacesService = spacesService;
    }

    /* =====================================================
       📸 UPLOAD SNAPSHOT
       Path: gallery/screenshots/
    ===================================================== */
    public FileUploadResponse uploadSnapshot(MultipartFile file) throws IOException {

        String timestamp = LocalDateTime.now().format(FORMATTER);

        String key = "gallery/screenshots/"
                + timestamp
                + "_"
                + sanitizeFileName(file.getOriginalFilename());

        spacesService.upload(
                key,
                file.getInputStream(),
                file.getSize(),
                file.getContentType()
        );

        return buildResponse(key);
    }

    /* =====================================================
       🎥 UPLOAD RECORDING
       Path: gallery/recordings/
    ===================================================== */
    public FileUploadResponse uploadRecording(MultipartFile file) throws IOException {

        String timestamp = LocalDateTime.now().format(FORMATTER);

        String key = "gallery/recordings/"
                + timestamp
                + "_"
                + sanitizeFileName(file.getOriginalFilename());

        spacesService.upload(
                key,
                file.getInputStream(),
                file.getSize(),
                file.getContentType()
        );

        return buildResponse(key);
    }

    /* =====================================================
       🖼 GET FULL GALLERY
       Returns ALL screenshots + recordings
       Newest first
    ===================================================== */
    public List<FileUploadResponse> getFullGallery() {

        List<FileUploadResponse> screenshots =
                spacesService.listObjects("gallery/screenshots/")
                        .stream()
                        .map(this::buildResponse)
                        .toList();

        List<FileUploadResponse> recordings =
                spacesService.listObjects("gallery/recordings/")
                        .stream()
                        .map(this::buildResponse)
                        .toList();

        return Stream.concat(screenshots.stream(), recordings.stream())
                .sorted((a, b) -> b.getKey().compareTo(a.getKey()))
                .collect(Collectors.toList());
    }

    /* =====================================================
       🗑 DELETE FILE
    ===================================================== */
    public void deleteFile(String key) {

        spacesService.delete(key);
    }

    /* =====================================================
       🔒 BUILD RESPONSE
    ===================================================== */
    private FileUploadResponse buildResponse(String key) {

        return FileUploadResponse.builder()
                .key(key)
                .url(spacesService.generatePublicUrl(key))
                .build();
    }

    /* =====================================================
       🔒 SANITIZE FILE NAME
    ===================================================== */
    private String sanitizeFileName(String originalName) {

        if (originalName == null) {
            return "file";
        }

        return originalName.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
    }
}