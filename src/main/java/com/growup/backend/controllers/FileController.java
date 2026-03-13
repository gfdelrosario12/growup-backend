package com.growup.backend.controllers;

import com.growup.backend.dto.FileUploadResponse;
import com.growup.backend.service.FileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:3000")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /* =====================================================
       📸 UPLOAD SNAPSHOT
       Stored in: gallery/screenshots/
    ===================================================== */
    @PostMapping("/snapshot")
    public ResponseEntity<?> uploadSnapshot(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "File is empty"));
            }
            return ResponseEntity.ok(
                    fileService.uploadSnapshot(file)
            );
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to upload snapshot: " + e.getMessage()));
        }
    }

    /* =====================================================
       🎥 UPLOAD RECORDING
       Stored in: gallery/recordings/
    ===================================================== */
    @PostMapping("/recording")
    public ResponseEntity<?> uploadRecording(
            @RequestParam("file") MultipartFile file
    ) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "File is empty"));
            }
            return ResponseEntity.ok(
                    fileService.uploadRecording(file)
            );
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to upload recording: " + e.getMessage()));
        }
    }

    /* =====================================================
       🖼 GET FULL GALLERY
       Returns all files from:
       - gallery/screenshots/
       - gallery/recordings/
    ===================================================== */
    @GetMapping("/gallery")
    public ResponseEntity<List<FileUploadResponse>> getFullGallery() {

        return ResponseEntity.ok(
                fileService.getFullGallery()
        );
    }

    /* =====================================================
       🗑 DELETE FILE
       Example:
       DELETE /api/files?key=gallery/screenshots/file.jpg
    ===================================================== */
    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteFile(
            @RequestParam String key
    ) {
        try {
            fileService.deleteFile(key);
            return ResponseEntity.ok(Map.of("status", "File deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to delete file: " + e.getMessage()));
        }
    }
}