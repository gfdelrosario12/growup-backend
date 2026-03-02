package com.growup.backend.controllers;

import com.growup.backend.dto.FileUploadResponse;
import com.growup.backend.service.FileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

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
    public ResponseEntity<FileUploadResponse> uploadSnapshot(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        return ResponseEntity.ok(
                fileService.uploadSnapshot(file)
        );
    }

    /* =====================================================
       🎥 UPLOAD RECORDING
       Stored in: gallery/recordings/
    ===================================================== */
    @PostMapping("/recording")
    public ResponseEntity<FileUploadResponse> uploadRecording(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        return ResponseEntity.ok(
                fileService.uploadRecording(file)
        );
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
    public ResponseEntity<Void> deleteFile(
            @RequestParam String key
    ) {

        fileService.deleteFile(key);

        return ResponseEntity.noContent().build();
    }
}