# 🎵 Audio Processing Service

A Spring Boot-based microservice designed for high-performance audio file ingestion and asynchronous processing with FFmpeg.

## 🚀 Status: Phase 2 Complete (Async Processing Pipeline)

The system now features a complete asynchronous processing pipeline with RabbitMQ message queuing and FFmpeg audio conversion. Uploads are ingested synchronously, then processed asynchronously with automatic metadata extraction and multi-format output generation.

### Key Features Implemented:

#### Phase 1: Ingestion Layer ✅
- **Robust File Ingestion**: Supports MULTIPART_FORM_DATA uploads via RESTful API
- **Smart Sanitization**: Collision-resistant naming using `System.currentTimeMillis()` + regex-sanitized filenames
- **Data Integrity**: Automated DTO/Entity mapping with MapStruct
- **Defensive Validation**: Whitelist-based extension validation (.wav, .mp3, .flac)
- **Clean API Responses**: Structured response DTOs without binary leakage

#### Phase 2: Async Processing ✅
- **RabbitMQ Integration**: Message-driven architecture with durable queues and manual acknowledgment
- **FFmpeg Processing**: Automated metadata extraction (duration, bitrate, format)
- **Multi-Format Output**: Generates 3 versions per beat:
  - `tagged.mp3` - MP3 with producer voice tag and ID3 metadata
  - `hq.mp3` - High-quality MP3 (48kHz, 320kbps, loudness normalized)
  - `hq.wav` - High-quality WAV (48kHz, 24-bit, loudness normalized)
- **Producer Voice Tags**: Automatic voice tag concatenation for branded beats
- **Status Management**: Real-time state transitions (PENDING → PROCESSING → COMPLETED/FAILED)
- **ACID Compliance**: Transaction boundaries with optimistic locking
- **SOLID Architecture**: Clean separation of concerns with strategy pattern for conversions

## 🏗️ Architecture

### Clean Architecture Layers
```
Presentation Layer (Controllers)
        ↓
Application Layer (Services, DTOs)
        ↓
Domain Layer (Entities, Business Logic)
        ↓
Infrastructure Layer (Storage, Messaging, FFmpeg)
```

### Processing Flow
```
1. Upload Beat (POST /api/beats/upload)
   ↓
2. Store in raw/ directory
   ↓
3. Save to PostgreSQL (PENDING)
   ↓
4. Publish to RabbitMQ
   ↓
5. Update status (PROCESSING)
   ↓
6. Consumer picks up message
   ↓
7. Extract metadata with FFmpeg
   ↓
8. Generate 3 output formats
   ↓
9. Update Beat entity (COMPLETED)
   ↓
10. Manual message acknowledgment
```

## 🛠 Tech Stack

- **Java 25** (OpenJDK Temurin)
- **Spring Boot 4.0.1** (Web, AMQP, Data JPA)
- **Spring Data JPA** (Hibernate 7.2.0)
- **PostgreSQL** (Relational database)
- **RabbitMQ** (Message broker)
- **FFmpeg** (Audio processing)
- **Lombok & MapStruct** (Code generation)
- **Maven** (Dependency management)

## 📂 Project Structure

```
src/main/java/com/progfilthi/audioprocessing/
├── config/                 # Configuration classes
│   └── RabbitMQConfig.java
├── domain/
│   ├── model/             # JPA Entities
│   │   ├── Beat.java
│   │   └── BeatStatus.java
│   ├── repository/        # Data access
│   │   └── BeatRepository.java
│   └── service/           # Domain logic
│       └── BeatDomainService.java
├── application/
│   ├── dto/               # Data Transfer Objects
│   ├── service/           # Application services
│   │   ├── BeatUploadService.java
│   │   └── BeatProcessingOrchestrator.java
│   └── mapper/            # MapStruct interfaces
├── infrastructure/
│   ├── messaging/         # RabbitMQ
│   │   ├── MessagePublisher.java
│   │   └── BeatProcessingConsumer.java
│   ├── storage/           # File operations
│   │   ├── FileStorage.java
│   │   └── LocalFileStorage.java
│   └── ffmpeg/            # Audio processing
│       ├── MetadataExtractor.java
│       ├── AudioConverter.java
│       └── strategy/      # Conversion strategies
│           ├── TaggedMp3Strategy.java
│           ├── HighQualityMp3Strategy.java
│           └── HighQualityWavStrategy.java
└── presentation/
    └── controller/        # REST endpoints
        └── BeatUploadController.java
```

## 📁 File Storage Structure

```
audio-uploads/
├── raw/                           # Original uploaded files
│   └── 1234567890_my_fire_beat.wav
├── processed/                     # Processed outputs
│   └── {beatId}/
│       ├── tagged.mp3             # With voice tag + metadata
│       ├── hq.mp3                 # High-quality MP3
│       └── hq.wav                 # High-quality WAV
└── voice-tags/                    # Producer voice tags
    └── default-tag.wav            # Your producer tag
```

## 🚦 Getting Started

### Prerequisites

1. **Java 25** installed
2. **PostgreSQL** running on port 5432
3. **RabbitMQ** running on port 5672
4. **FFmpeg** installed and in PATH
5. **Docker** (optional, for containerized services)

### Installation

#### Option 1: Using Docker Compose

```bash
# Start PostgreSQL and RabbitMQ
docker-compose up -d

# RabbitMQ Management UI will be available at http://localhost:15672
# Username: emma, Password: emmapass
```

#### Option 2: Manual Setup

**Install PostgreSQL:**
```bash
# macOS
brew install postgresql@17
brew services start postgresql@17

# Ubuntu
sudo apt-get install postgresql
sudo systemctl start postgresql
```

**Install RabbitMQ:**
```bash
# macOS
brew install rabbitmq
brew services start rabbitmq

# Ubuntu
sudo apt-get install rabbitmq-server
sudo systemctl start rabbitmq-server
```

**Install FFmpeg:**
```bash
# macOS
brew install ffmpeg

# Ubuntu
sudo apt-get install ffmpeg
```

### Configuration

1. **Create database:**
```sql
CREATE DATABASE "audio-processingDb";
```

2. **Configure application.yml:**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/audio-processingDb
    username: your_username
    password: your_password

app:
  upload:
    dir: /your/path/to/audio-uploads
  voice-tag:
    default: /your/path/to/audio-uploads/voice-tags/default-tag.wav
    enabled: true
```

3. **Setup voice tag directory:**
```bash
mkdir -p /your/path/to/audio-uploads/voice-tags
cp /path/to/your/producer-tag.wav /your/path/to/audio-uploads/voice-tags/default-tag.wav
```

### Running the Application

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Application starts on http://localhost:8080
```

## 🔌 API Usage

### Upload Beat

**Endpoint:** `POST /api/beats/upload`  
**Content-Type:** `multipart/form-data`

**Request:**
```bash
curl -X POST http://localhost:8080/api/beats/upload \
  -F "file=@path/to/beat.wav"
```

**Response:**
```json
{
  "id": 1,
  "title": "my_fire_beat",
  "originalFileName": "my_fire_beat.wav",
  "beatStatus": "PROCESSING",
  "createdAt": "2026-01-11T14:30:00"
}
```

### Check Processing Status

**Endpoint:** `GET /api/beats/{id}`

**Response:**
```json
{
  "id": 1,
  "title": "my_fire_beat",
  "beatStatus": "COMPLETED",
  "durationInSeconds": 180.5,
  "format": "pcm_s16le",
  "taggedPath": "/path/to/processed/1/tagged.mp3",
  "untaggedPath": "/path/to/processed/1/hq.mp3,/path/to/processed/1/hq.wav"
}
```

## 🎯 SOLID Principles Applied

- **Single Responsibility**: Each class has one reason to change
- **Open/Closed**: Strategy pattern allows new formats without modifying existing code
- **Liskov Substitution**: All strategies implement `ConversionStrategy` interface
- **Interface Segregation**: Small, focused interfaces (`FileStorage`, `ConversionStrategy`)
- **Dependency Inversion**: Services depend on abstractions, not concrete implementations

## 🔐 ACID Compliance

- **Atomicity**: Transactions wrap DB operations + message publishing
- **Consistency**: Status transition validation prevents invalid states
- **Isolation**: Optimistic locking with `@Version` field
- **Durability**: Manual RabbitMQ acknowledgment after successful processing

## 📊 Processing States

```
PENDING     → Initial state after upload
PROCESSING  → Message consumed, FFmpeg working
COMPLETED   → All outputs generated successfully
FAILED      → Processing error occurred
```

## 🎙️ Voice Tag Feature

### Current (Phase 1)
- Single producer voice tag for all beats
- Configured via `application.yml`
- Automatically prepended to tagged MP3 output
- Toggle on/off via `app.voice-tag.enabled`

### Future (Phase 2)
- User-uploaded voice tags
- Multiple tags per user
- Select tag per beat upload
- Tag management API endpoints

## 🐛 Troubleshooting

**Issue:** FFmpeg not found
```bash
# Check FFmpeg installation
ffmpeg -version

# If not in PATH, specify full path in application.yml
ffmpeg:
  path: /usr/local/bin/ffmpeg
```

**Issue:** RabbitMQ connection refused
```bash
# Check RabbitMQ status
sudo rabbitmq-server status

# Check port availability
lsof -i :5672
```

**Issue:** PostgreSQL connection error
```bash
# Check PostgreSQL status
pg_isready

# Verify database exists
psql -l | grep audio-processing
```

## ⏩ Next Steps (Phase 3)

- [ ] **AWS S3 Integration**: Migrate from local storage to cloud object storage
- [ ] **User Authentication**: Add JWT-based auth with Spring Security
- [ ] **User Voice Tags**: Allow users to upload custom voice tags
- [ ] **Real-time Notifications**: WebSocket for processing status updates
- [ ] **Admin Dashboard**: Beat management and analytics UI
- [ ] **BPM Detection**: Implement accurate tempo detection
- [ ] **Batch Processing**: Support bulk beat uploads
- [ ] **API Rate Limiting**: Prevent abuse with rate limits
- [ ] **Monitoring**: Add Prometheus metrics and Grafana dashboards
- [ ] **CI/CD Pipeline**: GitHub Actions for automated deployment

## 📝 License

This project is proprietary software. All rights reserved.

## 👨‍💻 Author

Built by **ProdByFilthi** - Professional beat production service
