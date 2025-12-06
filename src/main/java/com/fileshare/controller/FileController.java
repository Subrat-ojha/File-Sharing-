package com.fileshare.controller;

import java.nio.file.Path;
import com.fileshare.dto.FileUploadResponse;
import com.fileshare.exception.FileStorageException;
import com.fileshare.exception.InvalidFileException;
import com.fileshare.model.FileMetadata;
import com.fileshare.service.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Slf4j
@Tag(name = "File Controller", description = "APIs for file operations")

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final StorageService storageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file", description = "Upload a file to the server")
    public ResponseEntity<FileUploadResponse> uploadFile(
            @RequestParam("file") MultipartFile file) {
        
        log.info("Received file upload request for file: {}", file.getOriginalFilename());
        
        // Validate file
        if (file.isEmpty()) {
            throw new InvalidFileException("File is empty");
        }
        
        // Additional validation can be added here (file size, type, etc.)
        
        try {
            String fileId = storageService.store(file);
            
            String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/api/files/download/")
                    .path(fileId)
                    .toUriString();

            FileUploadResponse response = new FileUploadResponse(
                    fileId,
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getSize(),
                    fileDownloadUri
            );
            
            log.info("File uploaded successfully: {}", response);
            
            return ResponseEntity.created(URI.create(fileDownloadUri)).body(response);
            
        } catch (Exception e) {
            log.error("Error uploading file: {}", file.getOriginalFilename(), e);
            throw new FileStorageException("Failed to store file " + file.getOriginalFilename() + ". Please try again!");
        }
    }

    @GetMapping("/download/{fileId}")
    @Operation(summary = "Download a file", description = "Download a file using its unique identifier")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileId) {
        log.info("Received download request for file ID: {}", fileId);
        
        if (fileId == null || fileId.trim().isEmpty()) {
            throw new InvalidFileException("File ID cannot be empty");
        }
        
        FileMetadata metadata = storageService.getFileMetadata(fileId);
        Path filePath = storageService.load(fileId);
        
        Resource resource;
        try {
            resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("Could not read file: " + fileId);
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not read file: " + fileId, e);
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + metadata.getOriginalFilename() + "\"")
                .body(resource);
    }


    @RequiredArgsConstructor
    public static class FileUploadResponse {
        private final String fileId;
        private final String fileName;
        private final String fileType;
        private final long size;
        private final String downloadUrl;
    }
}
