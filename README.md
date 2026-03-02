# GrowUp Backend - REST API Middleware

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue.svg)](https://www.postgresql.org/)
[![MQTT](https://img.shields.io/badge/MQTT-IoT%20Protocol-purple.svg)](https://mqtt.org/)

## 📋 Table of Contents

- [Project Overview](#-project-overview)
- [System Architecture](#-system-architecture)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Core Modules Documentation](#-core-modules-documentation)
- [API Documentation](#-api-documentation)
- [Database Design](#-database-design)
- [Security Implementation](#-security-implementation)
- [Environment Variables](#-environment-variables)
- [Error Handling Strategy](#-error-handling-strategy)
- [Logging & Monitoring](#-logging--monitoring)
- [Setup & Installation](#-setup--installation)
- [Testing](#-testing)
- [Performance Considerations](#-performance-considerations)
- [Future Improvements](#-future-improvements)

---

## 🎯 Project Overview

**GrowUp Backend** is a production-grade REST API middleware system designed for **smart hydroponic/aquaponic IoT systems**. It serves as the central data orchestration layer between IoT devices (Raspberry Pi, sensors, cameras) and web/mobile frontends.

### Business Purpose

GrowUp enables automated urban farming by:
- Collecting real-time environmental sensor data from IoT devices
- Processing and analyzing water quality metrics
- Storing ML-based plant health analysis results
- Managing media files (snapshots, recordings) from IoT cameras
- Enabling remote device control via MQTT messaging
- Providing historical analytics for system optimization

### Key Backend Responsibilities

1. **Data Ingestion**: Accept sensor readings and ML results from IoT devices
2. **Analytics Processing**: Calculate water quality scores and health status
3. **Cloud Storage Integration**: Manage file uploads to DigitalOcean Spaces (S3-compatible)
4. **IoT Communication**: Publish control commands to devices via MQTT
5. **API Gateway**: Expose RESTful APIs for frontend applications
6. **Data Persistence**: Store time-series sensor data and ML results in PostgreSQL

---

## 🏗 System Architecture

### Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        FRONTEND LAYER                            │
│                  (React, Mobile Apps, Dashboards)                │
└──────────────────────────┬──────────────────────────────────────┘
                           │ REST API (HTTP/HTTPS)
                           ▼
┌─────────────────────────────────────────────────────────────────┐
│                     SPRING BOOT BACKEND                          │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐    │
│  │  Controllers   │  │   Services     │  │  Repositories  │    │
│  │   (REST API)   │──│  (Business     │──│   (Data       │    │
│  │                │  │   Logic)       │  │    Access)     │    │
│  └────────────────┘  └────────────────┘  └────────────────┘    │
│           │                   │                    │             │
│           │                   │                    │             │
│           ▼                   ▼                    ▼             │
│  ┌────────────────┐  ┌────────────────┐  ┌────────────────┐    │
│  │  MQTT Service  │  │  Spaces (S3)   │  │   PostgreSQL   │    │
│  │  (IoT Control) │  │  (File Storage)│  │   (Database)   │    │
│  └────────────────┘  └────────────────┘  └────────────────┘    │
└──────────┬─────────────────────┬─────────────────────┬──────────┘
           │                     │                     │
           │ MQTT Publish        │ S3 API             │ JDBC
           ▼                     ▼                     ▼
┌──────────────────┐  ┌──────────────────┐  ┌─────────────────┐
│  IoT Devices     │  │  DigitalOcean    │  │   PostgreSQL    │
│  (Raspberry Pi)  │  │  Spaces          │  │   Database      │
│  - Sensors       │  │  (Cloud Storage) │  │   Server        │
│  - Actuators     │  └──────────────────┘  └─────────────────┘
│  - Cameras       │
└──────────────────┘
```

### Layered Architecture

The backend follows a **3-tier layered architecture**:

#### 1. **Controller Layer** (Presentation)
- Handles HTTP requests/responses
- Input validation
- Routes requests to appropriate services
- Returns structured JSON responses

#### 2. **Service Layer** (Business Logic)
- Core business logic and data processing
- Analytics calculations (water quality scores, health status)
- Integration with external services (MQTT, S3)
- Transaction management

#### 3. **Repository Layer** (Data Access)
- Database operations via Spring Data JPA
- Query methods for data retrieval
- Entity persistence

### Data Flow

**IoT Device → Backend → Database:**
```
Sensor Reading (JSON) → POST /api/sensor-readings
  ↓
SensorReadingController.save()
  ↓
SensorReadingService.save()
  ├─ Analytics Processing (pH, temp, humidity checks)
  ├─ Calculate water quality score
  ├─ Set health status & alerts
  └─ SensorReadingRepository.save()
      ↓
    PostgreSQL
```

**Frontend → Backend → IoT Device:**
```
Control Request (JSON) → POST /api/devices/{id}/control
  ↓
DeviceController.controlDevice()
  ↓
MqttService.publish(topic, payload)
  ↓
MQTT Broker
  ↓
IoT Device Subscribes & Executes
```

### Integration Points

| Integration | Technology | Purpose |
|------------|------------|---------|
| **Database** | PostgreSQL | Persistent storage for sensor data, ML results |
| **MQTT Broker** | Eclipse Paho MQTT | Bi-directional IoT communication |
| **Cloud Storage** | DigitalOcean Spaces (S3) | Media file storage (images, videos) |
| **Frontend** | REST API | Data retrieval and visualization |
| **IoT Devices** | HTTP POST + MQTT | Data ingestion and device control |

---

## 🛠 Tech Stack

### Core Framework
- **Spring Boot 3.3.2** - Application framework
- **Java 21** - Programming language
- **Maven** - Build tool and dependency management

### Web & API
- **Spring Web** - RESTful API development
- **Spring Security** - Security configuration and CORS
- **Spring Boot Starter Validation** - Input validation

### Data & Persistence
- **Spring Data JPA** - ORM and data access layer
- **PostgreSQL** - Relational database
- **Hibernate** - JPA implementation

### IoT & Messaging
- **Eclipse Paho MQTT 1.2.5** - MQTT client for IoT communication

### Cloud Services
- **AWS SDK for Java 2.25.12** - S3-compatible client
- **DigitalOcean Spaces** - Object storage (S3-compatible)

### GraphQL (Experimental)
- **Spring Boot Starter GraphQL** - GraphQL API support

### Development Tools
- **Lombok** - Boilerplate code reduction
- **Spring Boot DevTools** - Development productivity

### Testing
- **Spring Boot Starter Test** - Unit and integration testing
- **JUnit 5** - Testing framework

---

## 📁 Project Structure

```
backend/
├── src/main/java/com/growup/backend/
│   ├── GrowUpBackendApplication.java          # Main entry point
│   │
│   ├── config/                                 # Configuration classes
│   │   ├── MqttConfig.java                    # MQTT client bean configuration
│   │   ├── SecurityConfig.java                # Security & CORS settings
│   │   └── SpacesConfig.java                  # S3 client configuration (DigitalOcean)
│   │
│   ├── controllers/                            # REST API endpoints
│   │   ├── DeviceController.java              # IoT device control APIs
│   │   ├── FileController.java                # File upload/download APIs
│   │   ├── MLResultController.java            # ML result retrieval APIs
│   │   ├── ModeController.java                # System mode switching APIs
│   │   └── SensorReadingController.java       # Sensor data APIs
│   │
│   ├── dto/                                    # Data Transfer Objects
│   │   └── FileUploadResponse.java            # File upload response DTO
│   │
│   ├── models/                                 # Entity & Request models
│   │   ├── DeviceControlRequest.java          # Device control request payload
│   │   ├── MLResult.java                      # ML result entity (JPA)
│   │   └── SensorReading.java                 # Sensor reading entity (JPA)
│   │
│   ├── repositories/                           # Data access layer
│   │   ├── MLResultRepository.java            # ML result CRUD operations
│   │   └── SensorReadingRepository.java       # Sensor data CRUD operations
│   │
│   └── service/                                # Business logic layer
│       ├── FileService.java                   # File management orchestration
│       ├── MLResultService.java               # ML result business logic
│       ├── MqttService.java                   # MQTT publish/subscribe logic
│       ├── SensorReadingService.java          # Sensor analytics & processing
│       └── SpacesService.java                 # S3 storage operations
│
├── src/main/resources/
│   ├── application.properties                  # Application configuration
│   └── schema.graphqls                        # GraphQL schema (experimental)
│
├── src/test/java/com/growup/backend/
│   └── BackendApplicationTests.java           # Basic Spring Boot tests
│
├── pom.xml                                     # Maven dependencies
├── mvnw                                        # Maven wrapper (Linux/Mac)
├── mvnw.cmd                                    # Maven wrapper (Windows)
└── HELP.md                                     # Spring Boot generated help
```

### Package Descriptions

| Package | Purpose |
|---------|---------|
| `config` | Spring configuration beans (MQTT, Security, S3) |
| `controllers` | REST API endpoints, request routing |
| `dto` | Data transfer objects for API responses |
| `models` | JPA entities and request payload models |
| `repositories` | Spring Data JPA interfaces for database access |
| `service` | Business logic, analytics, external integrations |

---

## 📦 Core Modules Documentation

### Configuration Module (`config/`)

#### **MqttConfig.java**
- **Purpose**: Creates and configures MQTT client bean
- **Responsibilities**:
  - Instantiates `MqttClient` with broker URL and client ID
  - Does NOT connect automatically (handled by `MqttService`)
  - Provides singleton MQTT client for dependency injection

#### **SecurityConfig.java**
- **Purpose**: Configures Spring Security and CORS
- **Responsibilities**:
  - Disables CSRF (suitable for stateless REST APIs)
  - Permits all requests (no authentication required currently)
  - Configures CORS to allow `http://localhost:3000` (frontend)
  - Allows GET, POST, PUT, DELETE, OPTIONS methods

#### **SpacesConfig.java**
- **Purpose**: Configures AWS S3 client for DigitalOcean Spaces
- **Responsibilities**:
  - Creates S3Client with DigitalOcean endpoint override
  - Configures credentials from environment variables
  - Sets region and endpoint URL

---

### Controller Module (`controllers/`)

#### **DeviceController.java**
- **Endpoints**: `/api/devices`
- **Purpose**: IoT device control via MQTT
- **Key Method**:
  - `POST /api/devices/{deviceId}/control` - Send control commands to devices

#### **FileController.java**
- **Endpoints**: `/api/files`
- **Purpose**: Media file management (snapshots, recordings)
- **Key Methods**:
  - `POST /api/files/snapshot` - Upload camera snapshot
  - `POST /api/files/recording` - Upload video recording
  - `GET /api/files/gallery` - Retrieve all gallery files
  - `DELETE /api/files?key={key}` - Delete file by key

#### **MLResultController.java**
- **Endpoints**: `/api/ml-results`
- **Purpose**: ML-based plant health analysis results
- **Key Methods**:
  - `POST /api/ml-results` - Save new ML result from IoT device
  - `GET /api/ml-results/latest` - Get most recent ML result
  - `GET /api/ml-results/history` - Get results by date range
  - `GET /api/ml-results/device/{deviceId}` - Get results by device

#### **ModeController.java**
- **Endpoints**: `/api/system`
- **Purpose**: System mode switching (AUTO/MANUAL)
- **Key Method**:
  - `POST /api/system/mode/{mode}` - Switch system mode

#### **SensorReadingController.java**
- **Endpoints**: `/api/sensor-readings`
- **Purpose**: Environmental sensor data management
- **Key Methods**:
  - `POST /api/sensor-readings` - Save new sensor reading
  - `GET /api/sensor-readings/latest` - Get most recent reading
  - `GET /api/sensor-readings/last-24h` - Get 24-hour history
  - `GET /api/sensor-readings/range` - Get readings by date range

---

### Service Module (`service/`)

#### **SensorReadingService.java**
- **Purpose**: Core analytics engine for sensor data
- **Key Features**:
  - **Auto-timestamping**: Sets timestamp if not provided
  - **Water Quality Scoring**: Calculates 0-100 quality score
  - **pH Analysis**: Validates pH levels (optimal: 6.5-7.5)
  - **Temperature Analysis**: Validates water temp (optimal: 20-26°C)
  - **Humidity Analysis**: Validates humidity (optimal: 40-90%)
  - **Health Status Classification**: Excellent / Good / Warning / Critical
  - **Alert System**: Sets alert flags for out-of-range values

**Scoring Logic:**
```java
Base Score: 100
- pH out of range (6.5-7.5): -20 points
- Temperature out of range (20-26°C): -15 points
- Humidity out of range (40-90%): -5 points
Final Score: clamped to 0-100
```

#### **MqttService.java**
- **Purpose**: MQTT communication with IoT devices
- **Key Features**:
  - **Safe Connection Handling**: Auto-reconnect with error tolerance
  - **Offline Mode**: Gracefully handles broker unavailability
  - **QoS 1**: At least once delivery guarantee
  - **Retained Messages**: Persists device state
  - **Authentication Support**: Optional username/password

#### **MLResultService.java**
- **Purpose**: ML result data management
- **Key Features**:
  - Auto-timestamping via `@PrePersist`
  - Multi-device support (deviceId filtering)
  - Historical data retrieval
  - Latest result queries for live dashboards

#### **FileService.java**
- **Purpose**: File upload orchestration
- **Key Features**:
  - **Timestamped Filenames**: Prevents collisions
  - **Filename Sanitization**: Removes unsafe characters
  - **Organized Storage**: Separate folders for snapshots/recordings
  - **Gallery Retrieval**: Combined view of all media files
  - **URL Generation**: Returns public-accessible URLs

#### **SpacesService.java**
- **Purpose**: Direct S3 operations for DigitalOcean Spaces
- **Key Features**:
  - Upload with public ACL
  - Delete objects
  - List objects by prefix
  - Generate public URLs

---

### Repository Module (`repositories/`)

#### **SensorReadingRepository.java**
- **Type**: Spring Data JPA Repository
- **Entity**: `SensorReading`
- **Custom Queries**:
  - `findTopByOrderByTimestampDesc()` - Latest reading
  - `findByTimestampBetween(start, end)` - Date range queries
  - `findByTimestampAfter(time)` - Readings after timestamp
  - `findByOverallStatus(status)` - Filter by health status

#### **MLResultRepository.java**
- **Type**: Spring Data JPA Repository
- **Entity**: `MLResult`
- **Custom Queries**:
  - `findByRecordedAtBetween(start, end)` - Historical data
  - `findByDeviceId(deviceId)` - Device-specific results
  - `findTop1ByOrderByRecordedAtDesc()` - Latest result

---

### Models Module (`models/`)

#### **SensorReading.java**
- **Type**: JPA Entity
- **Table**: `sensor_readings`
- **Fields**:
  - **Core Sensors**: waterTemp, phLevel, airTemp, lightLevel, humidity, airPressure
  - **Aqua Sensors**: dissolvedOxygen, waterLevel, waterFlow, ammonia
  - **Analytics**: waterQualityScore, healthStatus
  - **Alerts**: phAlert, temperatureAlert, dissolvedOxygenAlert, waterLevelAlert, waterFlowAlert, ammoniaAlert
  - **System Status**: overallStatus, timestamp

#### **MLResult.java**
- **Type**: JPA Entity
- **Table**: `ml_results`
- **Fields**:
  - `deviceId` - Optional multi-device support
  - `detectedSpecies` - Plant species classification
  - `healthPercent` - Plant health percentage
  - `currentHeight` - Plant height in cm
  - `leafCount` - Number of detected leaves
  - `recordedAt` - Auto-timestamped via `@PrePersist`
- **Indexes**:
  - `idx_ml_recorded_at` - Time-based queries
  - `idx_ml_device_id` - Device filtering

#### **DeviceControlRequest.java**
- **Type**: DTO
- **Purpose**: Request payload for device control
- **Fields**:
  - `action` - Command (e.g., ON, OFF) - Required
  - `value` - Optional parameter for future use

---

## 📡 API Documentation

### Base URL
```
http://localhost:8080/api
```

---

### **Sensor Readings API**

#### **POST /api/sensor-readings**
Save new sensor reading from IoT device.

**Request Body:**
```json
{
  "waterTemp": 23.5,
  "phLevel": 7.1,
  "airTemp": 24.0,
  "lightLevel": 350.0,
  "humidity": 65.0,
  "airPressure": 1013.25,
  "dissolvedOxygen": 7.5,
  "waterLevel": 85.0,
  "waterFlow": 2.3,
  "ammonia": 0.5
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "waterTemp": 23.5,
  "phLevel": 7.1,
  "waterQualityScore": 100.0,
  "healthStatus": "Excellent",
  "phAlert": false,
  "temperatureAlert": false,
  "timestamp": "2026-03-03T14:30:00"
}
```

---

#### **GET /api/sensor-readings/latest**
Get the most recent sensor reading.

**Response:** `200 OK`
```json
{
  "id": 123,
  "waterTemp": 23.5,
  "phLevel": 7.1,
  "waterQualityScore": 95.0,
  "healthStatus": "Excellent",
  "timestamp": "2026-03-03T14:30:00"
}
```

---

#### **GET /api/sensor-readings/last-24h**
Get all sensor readings from the last 24 hours.

**Response:** `200 OK`
```json
[
  {
    "id": 123,
    "waterTemp": 23.5,
    "phLevel": 7.1,
    "timestamp": "2026-03-03T14:30:00"
  },
  {
    "id": 122,
    "waterTemp": 23.2,
    "phLevel": 7.0,
    "timestamp": "2026-03-03T13:30:00"
  }
]
```

---

#### **GET /api/sensor-readings/range**
Get sensor readings within a date range.

**Query Parameters:**
- `start` (required) - ISO 8601 datetime (e.g., `2026-03-01T00:00:00`)
- `end` (required) - ISO 8601 datetime (e.g., `2026-03-02T23:59:59`)

**Example:**
```
GET /api/sensor-readings/range?start=2026-03-01T00:00:00&end=2026-03-02T23:59:59
```

**Response:** `200 OK` - Array of sensor readings

---

### **ML Results API**

#### **POST /api/ml-results**
Save ML analysis result from IoT device.

**Request Body:**
```json
{
  "deviceId": "raspberry-pi-001",
  "detectedSpecies": "Lettuce",
  "healthPercent": 92.5,
  "currentHeight": 15.3,
  "leafCount": 8
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "deviceId": "raspberry-pi-001",
  "detectedSpecies": "Lettuce",
  "healthPercent": 92.5,
  "currentHeight": 15.3,
  "leafCount": 8,
  "recordedAt": "2026-03-03T14:30:00"
}
```

---

#### **GET /api/ml-results/latest**
Get the most recent ML result.

**Response:** `200 OK` or `204 No Content`

---

#### **GET /api/ml-results/history**
Get ML results within a date range.

**Query Parameters:**
- `start` (required) - ISO 8601 datetime
- `end` (required) - ISO 8601 datetime

**Example:**
```
GET /api/ml-results/history?start=2026-03-01T00:00:00&end=2026-03-03T23:59:59
```

---

#### **GET /api/ml-results/device/{deviceId}**
Get all ML results from a specific device.

**Response:** `200 OK` - Array of ML results

---

#### **GET /api/ml-results/device/{deviceId}/history**
Get device-specific ML results within a date range.

**Query Parameters:**
- `start` (required)
- `end` (required)

---

### **Device Control API**

#### **POST /api/devices/{deviceId}/control**
Send control command to IoT device via MQTT.

**Path Parameter:**
- `deviceId` - Device identifier (e.g., `pump-001`, `light-001`)

**Request Body:**
```json
{
  "action": "ON",
  "value": "100"
}
```

**MQTT Topic Published:**
```
growup/device/{deviceId}/control
```

**MQTT Payload:**
```
ON:100
```

**Response:** `200 OK`
```json
"Device control sent"
```

---

### **System Mode API**

#### **POST /api/system/mode/{mode}**
Switch system operation mode.

**Path Parameter:**
- `mode` - Either `AUTO` or `MANUAL`

**MQTT Topic Published:**
```
growup/system/mode
```

**MQTT Payload:**
```
AUTO
```

**Response:** `200 OK`
```json
"System mode updated to AUTO"
```

---

### **File Management API**

#### **POST /api/files/snapshot**
Upload camera snapshot to cloud storage.

**Request:**
- Content-Type: `multipart/form-data`
- Field: `file` (image file)

**Response:** `200 OK`
```json
{
  "key": "gallery/screenshots/20260303_143000_snapshot.jpg",
  "url": "https://nyc3.digitaloceanspaces.com/your-bucket/gallery/screenshots/20260303_143000_snapshot.jpg"
}
```

---

#### **POST /api/files/recording**
Upload video recording to cloud storage.

**Request:**
- Content-Type: `multipart/form-data`
- Field: `file` (video file)

**Response:** `200 OK`
```json
{
  "key": "gallery/recordings/20260303_143000_recording.mp4",
  "url": "https://nyc3.digitaloceanspaces.com/your-bucket/gallery/recordings/20260303_143000_recording.mp4"
}
```

---

#### **GET /api/files/gallery**
Get all gallery files (snapshots + recordings).

**Response:** `200 OK`
```json
[
  {
    "key": "gallery/screenshots/20260303_143000_snapshot.jpg",
    "url": "https://..."
  },
  {
    "key": "gallery/recordings/20260303_140000_recording.mp4",
    "url": "https://..."
  }
]
```

---

#### **DELETE /api/files**
Delete file from cloud storage.

**Query Parameter:**
- `key` (required) - File key (e.g., `gallery/screenshots/file.jpg`)

**Example:**
```
DELETE /api/files?key=gallery/screenshots/20260303_143000_snapshot.jpg
```

**Response:** `204 No Content`

---

### API Response Status Codes

| Code | Meaning | Usage |
|------|---------|-------|
| `200` | OK | Successful GET/POST/PUT |
| `204` | No Content | Successful DELETE or empty result |
| `400` | Bad Request | Invalid input data |
| `404` | Not Found | Resource not found |
| `500` | Internal Server Error | Server-side error |

---

## 🗄 Database Design

### Database: PostgreSQL

### Entities & Tables

#### **sensor_readings**

**Purpose:** Store time-series environmental sensor data with analytics.

| Column | Type | Nullable | Description |
|--------|------|----------|-------------|
| `id` | BIGINT | NO | Primary key (auto-increment) |
| `water_temp` | DOUBLE | NO | Water temperature (°C) |
| `ph_level` | DOUBLE | NO | pH level (0-14) |
| `air_temp` | DOUBLE | YES | Air temperature (°C) |
| `light_level` | DOUBLE | YES | Light intensity (lux) |
| `humidity` | DOUBLE | YES | Relative humidity (%) |
| `air_pressure` | DOUBLE | YES | Air pressure (hPa) |
| `dissolved_oxygen` | DOUBLE | YES | Dissolved oxygen (mg/L) |
| `water_level` | DOUBLE | YES | Water level (cm or %) |
| `water_flow` | DOUBLE | YES | Water flow rate (L/min) |
| `ammonia` | DOUBLE | YES | Ammonia concentration (ppm) |
| `timestamp` | TIMESTAMP | NO | Reading timestamp |
| `water_quality_score` | DOUBLE | YES | Calculated score (0-100) |
| `health_status` | VARCHAR | YES | Excellent / Good / Warning / Critical |
| `ph_alert` | BOOLEAN | YES | pH out of range alert |
| `temperature_alert` | BOOLEAN | YES | Temperature out of range alert |
| `dissolved_oxygen_alert` | BOOLEAN | YES | DO out of range alert |
| `water_level_alert` | BOOLEAN | YES | Water level alert |
| `water_flow_alert` | BOOLEAN | YES | Water flow alert |
| `ammonia_alert` | BOOLEAN | YES | Ammonia alert |
| `overall_status` | VARCHAR | YES | NORMAL / ATTENTION / CRITICAL |

**Indexes:**
- Primary key on `id`
- Index on `timestamp` (for time-based queries)

---

#### **ml_results**

**Purpose:** Store ML-based plant health analysis results.

| Column | Type | Nullable | Description |
|--------|------|----------|-------------|
| `id` | BIGINT | NO | Primary key (auto-increment) |
| `device_id` | VARCHAR | YES | Device identifier |
| `detected_species` | VARCHAR | YES | Plant species name |
| `health_percent` | FLOAT | YES | Health percentage (0-100) |
| `current_height` | FLOAT | YES | Plant height (cm) |
| `leaf_count` | INT | YES | Number of leaves detected |
| `recorded_at` | TIMESTAMP | NO | Timestamp (auto-set via @PrePersist) |

**Indexes:**
- Primary key on `id`
- Index on `recorded_at` - `idx_ml_recorded_at`
- Index on `device_id` - `idx_ml_device_id`

---

### Entity Relationships

Currently, the system uses a **flat schema** with no foreign key relationships. This design choice supports:
- High write throughput for IoT data ingestion
- Simplified queries for time-series data
- Flexibility for multi-device deployments

**Potential Future Relationships:**
```
Tower (1) ──── (N) Plant
Plant (1) ──── (N) MLResult
Plant (1) ──── (N) SensorReading
```

---

### Schema Management

**Strategy:** Hibernate `ddl-auto=update`

```properties
spring.jpa.hibernate.ddl-auto=update
```

**Behavior:**
- Auto-creates tables on first run
- Auto-updates schema when entities change
- **Not recommended for production** - use Flyway/Liquibase instead

**Production Recommendation:**
- Use **Flyway** or **Liquibase** for versioned schema migrations
- Set `ddl-auto=validate` in production

---

## 🔒 Security Implementation

### Authentication

**Current Status:** **No authentication required**

```java
.authorizeHttpRequests(auth -> auth
    .anyRequest().permitAll()
);
```

All API endpoints are publicly accessible. This is suitable for:
- Development environments
- Internal network deployments
- Trusted IoT device communication

### Authorization

**Current Status:** None implemented

### CORS Configuration

**Allowed Origins:**
```java
config.setAllowedOrigins(List.of(
    "http://localhost:3000"
));
```

**Allowed Methods:**
- GET
- POST
- PUT
- DELETE
- OPTIONS

**Allowed Headers:** All (`*`)

**Credentials:** Enabled (`allowCredentials: true`)

### CSRF Protection

**Status:** Disabled

```java
.csrf(csrf -> csrf.disable())
```

**Rationale:** Stateless REST API design does not require CSRF protection.

### Environment Variable Usage

All sensitive credentials are externalized:

```properties
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
mqtt.username=${MQTT_USERNAME:}
mqtt.password=${MQTT_PASSWORD:}
spaces.access-key=${SPACES_ACCESS_KEY}
spaces.secret-key=${SPACES_SECRET_KEY}
```

**No hardcoded secrets in source code.**

### Input Validation

**Framework:** Jakarta Bean Validation (Hibernate Validator)

**Example:**
```java
@NotBlank
private String action;
```

### Secure Communication

**Recommendations for Production:**
1. Enable HTTPS (TLS/SSL)
2. Configure MQTTS (MQTT over TLS)
3. Use PostgreSQL SSL connections (`sslmode=require`)
4. Implement JWT-based authentication
5. Add role-based authorization

---

## 🔧 Environment Variables

### Required Variables

| Variable | Description | Example | Required |
|----------|-------------|---------|----------|
| `DB_HOST` | PostgreSQL host | `localhost` | NO (default: localhost) |
| `DB_PORT` | PostgreSQL port | `5432` | NO (default: 5432) |
| `DB_NAME` | Database name | `growup` | NO (default: growup) |
| `DB_USERNAME` | Database username | `postgres` | NO (default: postgres) |
| `DB_PASSWORD` | Database password | `your_password` | NO (default: postgres) |
| `DB_SSL_MODE` | PostgreSQL SSL mode | `disable` | NO (default: disable) |
| `MQTT_BROKER` | MQTT broker URL | `tcp://localhost:1883` | NO (default: tcp://localhost:1883) |
| `MQTT_CLIENT_ID` | MQTT client ID | `growup-backend` | NO (default: growup-backend) |
| `MQTT_USERNAME` | MQTT username | `mqttuser` | NO (optional) |
| `MQTT_PASSWORD` | MQTT password | `mqttpass` | NO (optional) |
| `SPACES_ACCESS_KEY` | DigitalOcean Spaces access key | `DO00XXXXXXXXXXXXX` | **YES** |
| `SPACES_SECRET_KEY` | DigitalOcean Spaces secret key | `xxxxxxxxxxxxxxxxxxx` | **YES** |
| `SPACES_REGION` | Spaces region | `nyc3` | NO (default: nyc3) |
| `SPACES_ENDPOINT` | Spaces endpoint URL | `https://nyc3.digitaloceanspaces.com` | NO (default: nyc3) |
| `SPACES_BUCKET` | Spaces bucket name | `growup-media` | **YES** |

### Setting Environment Variables

#### Linux/Mac:
```bash
export DB_PASSWORD="your_password"
export MQTT_BROKER="tcp://broker.example.com:1883"
export SPACES_ACCESS_KEY="DO00XXXXXXXXXXXXX"
export SPACES_SECRET_KEY="xxxxxxxxxxxxxxxxxxx"
export SPACES_BUCKET="growup-media"
```

#### Windows (PowerShell):
```powershell
$env:DB_PASSWORD="your_password"
$env:SPACES_ACCESS_KEY="DO00XXXXXXXXXXXXX"
```

#### Docker Compose:
```yaml
environment:
  - DB_PASSWORD=your_password
  - SPACES_ACCESS_KEY=DO00XXXXXXXXXXXXX
  - SPACES_SECRET_KEY=xxxxxxxxxxxxxxxxxxx
  - SPACES_BUCKET=growup-media
```

---

## ⚠️ Error Handling Strategy

### Exception Handling Approach

**Current Implementation:** Spring Boot default error handling

**Default Behavior:**
- Returns HTTP 500 for unhandled exceptions
- Returns HTTP 400 for validation errors
- Logs stack traces to console

### Service-Level Error Handling

#### **MqttService**
```java
// Gracefully handles broker unavailability
try {
    mqttClient.connect(options);
} catch (Exception e) {
    System.out.println("⚠ MQTT Broker not available. Running in offline mode.");
}
```

**No exception propagation** - service continues operating even if MQTT is offline.

#### **SensorReadingService**
```java
public SensorReading getLatest() {
    return repository.findTopByOrderByTimestampDesc()
        .orElseThrow(() -> new RuntimeException("No sensor readings found in database"));
}
```

**Throws RuntimeException** if no data exists - should be caught by a global exception handler.

### Future Improvements

**Recommended Implementation:**
1. **Global Exception Handler** with `@ControllerAdvice`
2. **Custom Exception Classes** (`ResourceNotFoundException`, `InvalidDataException`)
3. **Structured Error Responses**:
   ```json
   {
     "timestamp": "2026-03-03T14:30:00",
     "status": 404,
     "error": "Not Found",
     "message": "No sensor readings found",
     "path": "/api/sensor-readings/latest"
   }
   ```

---

## 📊 Logging & Monitoring

### Logging Framework

**Default:** Spring Boot Logback

### Log Configuration

```properties
# SQL Logging
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

**Output:** Formatted SQL queries to console

### Log Levels

**Default Levels:**
- Root: INFO
- Spring Framework: INFO
- Hibernate: INFO (SQL visible)

### Logging Locations

**Console Output:**
- Application startup logs
- SQL queries
- MQTT connection status
- Error stack traces

### Custom Logging in Services

#### **MqttService**
```java
System.out.println("✅ MQTT Connected");
System.out.println("⚠ MQTT Broker not available. Running in offline mode.");
System.out.println("❌ Failed to publish to topic: " + topic);
```

### Monitoring Approach

**Current:** Console logs only

**Recommended for Production:**
1. **Structured Logging** - Use SLF4J with JSON format
2. **Log Aggregation** - ELK Stack (Elasticsearch, Logback, Kibana)
3. **Application Monitoring** - Spring Boot Actuator + Prometheus + Grafana
4. **Health Checks** - `/actuator/health` endpoint
5. **Metrics** - Request counts, response times, error rates

---

## 🚀 Setup & Installation

### Prerequisites

- **Java 21** or higher
- **Maven 3.8+** (or use included `mvnw`)
- **PostgreSQL 14+** (running locally or remote)
- **MQTT Broker** (optional - Mosquitto recommended)
- **DigitalOcean Spaces** account (or S3-compatible storage)

### Local Setup Instructions

#### 1. Clone the Repository
```bash
git clone <repository-url>
cd backend
```

#### 2. Set Up PostgreSQL Database

**Create Database:**
```sql
CREATE DATABASE growup;
CREATE USER growupuser WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE growup TO growupuser;
```

**Set Environment Variables:**
```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=growup
export DB_USERNAME=growupuser
export DB_PASSWORD=your_password
```

#### 3. Set Up MQTT Broker (Optional)

**Install Mosquitto:**
```bash
# Ubuntu/Debian
sudo apt-get install mosquitto mosquitto-clients

# Mac
brew install mosquitto

# Start Mosquitto
mosquitto -v
```

**Configure MQTT:**
```bash
export MQTT_BROKER=tcp://localhost:1883
export MQTT_USERNAME=  # Leave empty for anonymous
export MQTT_PASSWORD=
```

#### 4. Configure DigitalOcean Spaces

**Create Spaces Bucket:**
1. Log in to DigitalOcean
2. Create a new Space (e.g., `growup-media`)
3. Generate API keys (Spaces access key + secret key)

**Set Environment Variables:**
```bash
export SPACES_ACCESS_KEY=DO00XXXXXXXXXXXXX
export SPACES_SECRET_KEY=xxxxxxxxxxxxxxxxxxx
export SPACES_BUCKET=growup-media
export SPACES_REGION=nyc3
export SPACES_ENDPOINT=https://nyc3.digitaloceanspaces.com
```

#### 5. Build the Application

**Using Maven Wrapper (recommended):**
```bash
./mvnw clean install
```

**Using System Maven:**
```bash
mvn clean install
```

#### 6. Run the Application

**Development Mode:**
```bash
./mvnw spring-boot:run
```

**Production JAR:**
```bash
./mvnw clean package
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

#### 7. Verify Installation

**Check Health:**
```bash
curl http://localhost:8080/api/sensor-readings
```

**Expected Response:** `[]` (empty array if no data yet)

---

### Production Deployment

#### Build Production JAR
```bash
./mvnw clean package -DskipTests
```

**Output:** `target/backend-0.0.1-SNAPSHOT.jar`

#### Deploy to Server

**Using systemd (Linux):**

Create `/etc/systemd/system/growup-backend.service`:
```ini
[Unit]
Description=GrowUp Backend API
After=network.target

[Service]
Type=simple
User=growup
WorkingDirectory=/opt/growup-backend
ExecStart=/usr/bin/java -jar /opt/growup-backend/backend-0.0.1-SNAPSHOT.jar
Restart=on-failure

Environment="DB_HOST=prod-db.example.com"
Environment="DB_PASSWORD=secure_password"
Environment="SPACES_ACCESS_KEY=DO00XXX"
Environment="SPACES_SECRET_KEY=xxxxxxxxx"
Environment="SPACES_BUCKET=growup-production"

[Install]
WantedBy=multi-user.target
```

**Start Service:**
```bash
sudo systemctl daemon-reload
sudo systemctl start growup-backend
sudo systemctl enable growup-backend
```

#### Docker Deployment

**Dockerfile:**
```dockerfile
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Build & Run:**
```bash
docker build -t growup-backend .
docker run -d -p 8080:8080 \
  -e DB_HOST=postgres \
  -e DB_PASSWORD=password \
  -e SPACES_ACCESS_KEY=DO00XXX \
  -e SPACES_SECRET_KEY=xxx \
  -e SPACES_BUCKET=growup \
  growup-backend
```

---

## 🧪 Testing

### Test Structure

```
src/test/java/com/growup/backend/
└── BackendApplicationTests.java
```

### Running Tests

**All Tests:**
```bash
./mvnw test
```

**Specific Test:**
```bash
./mvnw test -Dtest=BackendApplicationTests
```

### Test Coverage

**Current Status:** Basic Spring Boot context loading test only.

**Recommended Test Coverage:**

| Layer | Test Type | Coverage Goal |
|-------|-----------|---------------|
| Controllers | Integration Tests | 80%+ |
| Services | Unit Tests | 90%+ |
| Repositories | Integration Tests | 80%+ |

### Sample Test Implementation

**Unit Test Example (Service):**
```java
@SpringBootTest
class SensorReadingServiceTest {
    
    @Autowired
    private SensorReadingService service;
    
    @Test
    void testWaterQualityScoreCalculation() {
        SensorReading reading = new SensorReading();
        reading.setWaterTemp(23.0);
        reading.setPhLevel(7.0);
        
        SensorReading result = service.save(reading);
        
        assertEquals(100.0, result.getWaterQualityScore());
        assertEquals("Excellent", result.getHealthStatus());
    }
}
```

**Integration Test Example (Controller):**
```java
@SpringBootTest
@AutoConfigureMockMvc
class SensorReadingControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testGetLatestSensorReading() throws Exception {
        mockMvc.perform(get("/api/sensor-readings/latest"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
```

---

## ⚡ Performance Considerations

### Database Optimization

#### **Indexes**
- `ml_results.recorded_at` - Optimizes time-based queries
- `ml_results.device_id` - Optimizes device filtering
- Auto-index on primary keys

#### **Connection Pooling**
Spring Boot uses **HikariCP** by default (fastest connection pool).

**Default Configuration:**
```properties
spring.datasource.hikari.maximum-pool-size=10
```

### Query Optimization

**Efficient Repository Methods:**
```java
// Good: Uses indexed timestamp
findByTimestampBetween(start, end)

// Good: Limits result set
findTopByOrderByTimestampDesc()
```

### API Performance

**Pagination Not Implemented:**
- Current endpoints return full result sets
- **Recommendation:** Add Spring Data Pageable support

**Example:**
```java
@GetMapping
public Page<SensorReading> getAll(Pageable pageable) {
    return repository.findAll(pageable);
}
```

### Async Processing

**Current Status:** All operations are synchronous.

**Recommendation:**
- Use `@Async` for MQTT publishing
- Use `CompletableFuture` for S3 uploads
- Implement background jobs for analytics

### Caching

**Current Status:** No caching implemented.

**Recommendation:** Use Spring Cache with Redis

```java
@Cacheable("latest-sensor-reading")
public SensorReading getLatest() {
    return repository.findTopByOrderByTimestampDesc()
        .orElseThrow(...);
}
```

### Scalability Considerations

| Component | Current | Recommended for Scale |
|-----------|---------|----------------------|
| **Database** | Single PostgreSQL | Master-slave replication, read replicas |
| **File Storage** | DigitalOcean Spaces | CDN integration |
| **MQTT** | Single broker | Clustered MQTT (HiveMQ, EMQ X) |
| **Backend** | Single instance | Load balancer + multiple instances |

---

## 🔮 Future Improvements

### Security Enhancements
1. **JWT Authentication** - Secure API access
2. **Role-Based Authorization** - Admin, User, IoT Device roles
3. **API Rate Limiting** - Prevent abuse
4. **Input Sanitization** - Enhanced XSS/SQL injection prevention

### Feature Enhancements
1. **WebSocket Support** - Real-time sensor data streaming
2. **GraphQL API** - Flexible query interface (schema already exists)
3. **Email/SMS Alerts** - Notify users of critical conditions
4. **Data Export** - CSV/Excel export for analytics
5. **Multi-Tenancy** - Support multiple users/farms

### Architecture Improvements
1. **Event-Driven Architecture** - Spring Cloud Stream + Kafka
2. **Microservices** - Split into Sensor Service, ML Service, File Service
3. **API Gateway** - Spring Cloud Gateway
4. **Service Discovery** - Eureka/Consul

### DevOps
1. **CI/CD Pipeline** - GitHub Actions / Jenkins
2. **Containerization** - Docker Compose / Kubernetes
3. **Monitoring** - Spring Boot Actuator + Prometheus + Grafana
4. **Log Aggregation** - ELK Stack
5. **Database Migrations** - Flyway/Liquibase

### Analytics
1. **Advanced Analytics** - Predictive maintenance using historical data
2. **Dashboard Metrics** - Plant growth trends, water consumption
3. **ML Model Integration** - Real-time plant disease detection
4. **Reporting** - Automated weekly/monthly reports

### Testing
1. **Comprehensive Unit Tests** - 90%+ coverage
2. **Integration Tests** - End-to-end API testing
3. **Performance Testing** - JMeter/Gatling load tests
4. **Contract Testing** - Pact for API contracts

---

## 📝 License

This project is proprietary software developed for the GrowUp smart farming system.

---

## 👥 Contributors

**Backend Development Team** - GrowUp Project

---

## 📞 Support

For technical support or questions:
- **Documentation**: This README
- **Issue Tracker**: (Add your issue tracker URL)
- **Email**: (Add support email)

---

## 🎉 Acknowledgments

- **Spring Boot** - Application framework
- **Eclipse Paho** - MQTT client library
- **PostgreSQL** - Database system
- **DigitalOcean** - Cloud infrastructure

---

**Version:** 0.0.1-SNAPSHOT  
**Last Updated:** March 3, 2026  
**Java Version:** 21  
**Spring Boot Version:** 3.3.2

