# 🎵 Audio Processing Service

A Spring Boot-based microservice designed for high-performance audio file ingestion and asynchronous processing.

## 🚀 Status: Phase 1 Complete (Ingestion Layer)

Current progress covers the Synchronous Ingestion Pipeline. The system successfully handles multipart file uploads, validates audio formats, sanitizes metadata, and persists records to a PostgreSQL database while storing physical binaries locally.

### Key Features Implemented Today:

- **Robust File Ingestion**: Supports MULTIPART_FORM_DATA uploads via a RESTful API.
- **Smart Sanitization**: Implemented a naming strategy that combines `System.currentTimeMillis()` with regex-sanitized filenames to prevent collisions and S3-incompatible characters.
- **Data Integrity**: Automated mapping between DTOs and Entities using MapStruct, with manual enrichment for file-system metadata.
- **Defensive Validation**: Whitelist-based extension validation (.wav, .mp3, .flac) and null-safe file handling.
- **Clean API Responses**: Implemented a `BeatResponseDto` to ensure the API returns meaningful metadata without leaking binary stream fields.

## 🛠 Tech Stack

- Java 25 (OpenJDK Temurin)
- Spring Boot 4.0.1
- Spring Data JPA (Hibernate 7.2.0)
- PostgreSQL (Database)
- Lombok & MapStruct (Boilerplate reduction and object mapping)
- Maven (Dependency management)

## 📂 Project Structure
```
src/main/java/com/progfilthi/audioprocessing/
├── controllers/    # REST Endpoints (BeatUploadController)
├── dtos/           # Data Transfer Objects (Upload, Metadata, Response)
├── models/         # JPA Entities (Beat)
├── services/       # Core Logic (BeatUploadService)
├── repositories/   # Database Access (BeatUploadRepository)
└── mappers/        # MapStruct Interfaces
```

## 🚦 Getting Started

### Prerequisites

- PostgreSQL instance named `audio-processingDb`.
- Java 25 installed.
- Configure your local upload directory in `src/main/resources/application.properties`:
```properties
app.upload.dir=/Users/yourname/path/to/uploads
```

### API Usage

**Endpoint**: `POST /api/beats/upload`  
**Consumes**: `multipart/form-data`

**Example Response**:
```json
{
    "id": 1,
    "title": "my_fire_beat",
    "originalFileName": "my_fire_beat.wav",
    "beatStatus": "PENDING",
    "createdAt": "2026-01-10T21:17:37"
}
```

## ⏩ Next Steps (Tomorrow)

- [ ] **RabbitMQ Integration**: Offload processing tasks to a message broker.
- [ ] **FFmpeg Worker**: Implement background metadata extraction (BPM, Duration, Bitrate).
- [ ] **Status Updates**: Implement real-time status transitions from PENDING to COMPLETED.
- [ ] **AWS S3 Migration**: Transition from local storage to cloud-native object storage.
