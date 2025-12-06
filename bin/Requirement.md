{
  "project_description": "Create a Spring Boot application for anonymous file sharing over the internet. Users can upload a file WITHOUT login or signup. After upload, the server generates a temporary unique download link. The link should expire after a configurable time (default 24 hours). The app must be minimal, secure and production-ready.",
  
  "requirements": {
    "tech_stack": ["Spring Boot 3.x", "Java 17+", "Spring Web", "Spring Validation", "Spring Scheduling"],
    "features": {
      "upload": {
        "method": "POST /upload",
        "accepts": "MultipartFile",
        "validations": ["max file size limit", "allowed mime types"],
        "response": "JSON with unique download URL"
      },
      "download": {
        "method": "GET /download/{fileId}",
        "returns": "file as attachment",
        "behaviour": "If file expired, return 410 Gone"
      },
      "storage": {
        "type": "local temporary disk folder",
        "file_naming": "UUID + original extension",
        "background_cleanup": "Scheduled task every hour to delete expired files"
      },
      "security": {
        "cors": "allow all for testing",
        "rate_limit": "basic upload size and frequency limit"
      }
    }
  },

  "implementation_details": {
    "entities": {
      "FileMeta": {
        "id": "UUID",
        "originalName": "String",
        "storedName": "String",
        "uploadTime": "Instant",
        "expiryTime": "Instant",
        "fileSize": "long",
        "downloadCount": "int"
      }
    },
    "storage_folder": "uploads/",
    "expiry_duration_hours": 24,
    "unique_link_format": "https://<server>/download/{uuid}"
  },

  "deliverables": [
    "UploadController.java",
    "DownloadController.java",
    "FileStorageService.java",
    "FileCleanupScheduler.java",
    "FileMetaRepository.java (in-memory or H2)",
    "application.properties with file size limits",
    "README.md with run instructions"
  ]
}
