package com.fileshare.repository;

import com.fileshare.model.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, String> {
    Optional<FileMetadata> findByStoredFilename(String storedFilename);
    
    void deleteByExpiryTimeBefore(Instant expiryTime);
}
