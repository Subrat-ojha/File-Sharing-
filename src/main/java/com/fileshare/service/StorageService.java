package com.fileshare.service;

import com.fileshare.config.StorageProperties;
import com.fileshare.exception.FileStorageException;
import com.fileshare.exception.ResourceNotFoundException;
import com.fileshare.model.FileMetadata;
import com.fileshare.repository.FileMetadataRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class StorageService {

    private final StorageProperties properties;
    private final FileMetadataRepository fileMetadataRepository;
    private Path rootLocation;

    @PostConstruct
    public void init() {
        try {
            this.rootLocation = Paths.get(properties.getLocation());
            Files.createDirectories(rootLocation);
            log.info("Storage initialized at: {}", rootLocation.toAbsolutePath());
        } catch (IOException e) {
            throw new FileStorageException("Could not initialize storage", e);
        }
    }

    public String store(MultipartFile file) {
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = "";
        
        if (originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        String fileId = UUID.randomUUID().toString() + fileExtension;
        
        try {
            if (file.isEmpty()) {
                throw new FileStorageException("Failed to store empty file " + originalFilename);
            }
            
            if (!properties.getAllowedMimeTypes().contains(file.getContentType())) {
                throw new FileStorageException("File type not allowed: " + file.getContentType());
            }
            
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, this.rootLocation.resolve(fileId),
                        StandardCopyOption.REPLACE_EXISTING);
                
                // Store metadata in database
                FileMetadata metadata = FileMetadata.builder()
                        .storedFilename(fileId)
                        .originalFilename(originalFilename)
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .expiryTime(Instant.now().plus(properties.getLinkExpirationHours(), ChronoUnit.HOURS))
                        .build();
                
                fileMetadataRepository.save(metadata);
                log.info("Stored file: {}", fileId);
                return fileId;
            }
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file " + originalFilename, e);
        }
    }

    public FileMetadata getFileMetadata(String fileId) {
        return fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + fileId));
    }

    public Path load(String fileId) {
        FileMetadata metadata = getFileMetadata(fileId);
        return rootLocation.resolve(metadata.getStoredFilename())
                .normalize().toAbsolutePath();
    }

    public void deleteFile(String fileId) {
        try {
            Files.deleteIfExists(rootLocation.resolve(fileId));
            fileMetadataRepository.deleteById(fileId);
            log.info("Deleted file: {}", fileId);
        } catch (IOException e) {
            throw new FileStorageException("Failed to delete file: " + fileId, e);
        }
    }

    @Scheduled(cron = "${app.storage.cleanup-cron}")
    @Transactional
    public void cleanupExpiredFiles() {
        log.info("Starting cleanup of expired files...");
        
        Instant now = Instant.now();
        fileMetadataRepository.deleteByExpiryTimeBefore(now);
        
        log.info("Cleanup completed.");
    }


}
