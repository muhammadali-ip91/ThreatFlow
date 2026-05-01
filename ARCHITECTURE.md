# ThreatFlow - Threat Intelligence Processing Platform

## System Architecture

### Overview
ThreatFlow is a distributed microservices-based cybersecurity platform that ingests, processes, ranks, and serves Indicators of Compromise (IOCs) such as IP addresses and domain names. The system integrates external threat intelligence sources and processes data through an event-driven architecture.

---

## 1. System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                        External Threat Sources                          │
│  ┌──────────────────┐              ┌──────────────────┐                 │
│  │   AbuseIPDB      │              │  AlienVault OTX  │                 │
│  │     API          │              │      API         │                 │
│  └────────┬─────────┘              └────────┬─────────┘                 │
└───────────┼──────────────────────────────────┼─────────────────────────┘
            │                                  │
            └──────────────┬───────────────────┘
                           │
            ┌──────────────▼──────────────┐
            │  Ingestion Service          │
            │  (Data Fetching)            │
            └──────────────┬──────────────┘
                           │
            ┌──────────────▼──────────────┐
            │  Extraction Service         │
            │  (IOC Parsing & Validation) │
            └──────────────┬──────────────┘
                           │
        ┌──────────────────▼──────────────────┐
        │    Apache Kafka Message Bus         │
        │  ┌────────────────────────────────┐ │
        │  │  ioc-extraction Topic          │ │
        │  │  ioc-processing Topic          │ │
        │  │  ioc-ranking Topic             │ │
        │  │  ioc-storage Topic             │ │
        │  └────────────────────────────────┘ │
        └──────────────────┬───────────────────┘
                           │
        ┌──────────────────┴──────────────────┐
        │                                     │
        ▼                                     ▼
┌──────────────────────┐        ┌──────────────────────┐
│ Processing Service   │        │  Ranking Service     │
│ (Validation &        │        │  (Severity Scoring)  │
│  Filtering)          │        │                      │
└──────────────────────┘        └──────────────────────┘
        │                                     │
        └──────────────────┬───────────────────┘
                           │
            ┌──────────────▼──────────────┐
            │  External Ranking API       │
            │  (Severity Calculation)     │
            └──────────────┬──────────────┘
                           │
            ┌──────────────▼──────────────┐
            │  Storage Service            │
            │  (Database Operations)      │
            └──────────────┬──────────────┘
                           │
            ┌──────────────▼──────────────┐
            │   MySQL Database            │
            │   (IOC Storage)             │
            └─────────────────────────────┘
                           │
            ┌──────────────▼──────────────┐
            │   Query & Analytics API     │
            │   (REST Endpoints)          │
            └─────────────────────────────┘
```

---

## 2. Microservices Components

### 2.1 Ingestion Service
**Purpose**: Fetches threat intelligence data from external APIs

**Responsibilities**:
- Connect to AbuseIPDB API
- Connect to AlienVault OTX API
- Handle authentication and rate limiting
- Manage API errors and retries

**Endpoints**:
- `POST /api/v1/ingestion/abuseipdb?ipAddress={ip}`
- `POST /api/v1/ingestion/alienvault`
- `POST /api/v1/ingestion/all`

---

### 2.2 Extraction Service
**Purpose**: Parses JSON responses and extracts IOCs

**Responsibilities**:
- Parse AbuseIPDB JSON responses
- Parse AlienVault OTX JSON responses
- Extract IP addresses and domain names
- Validate IOC format
- Normalize data format

**Key Methods**:
- `extractFromAbuseIPDB(String jsonResponse)`
- `extractFromAlienVault(String jsonResponse)`
- `extractFromMultipleSources(...)`

---

### 2.3 Kafka Producer Service
**Purpose**: Publishes extracted IOCs to Kafka topics

**Responsibilities**:
- Publish to `ioc-extraction` topic
- Publish to `ioc-processing` topic
- Publish to `ioc-ranking` topic
- Publish to `ioc-storage` topic
- Handle message serialization

**Topics**:
| Topic | Purpose | Partitions |
|-------|---------|-----------|
| ioc-extraction | Raw extracted IOCs | 3 |
| ioc-processing | Validated IOCs | 3 |
| ioc-ranking | IOCs ready for ranking | 3 |
| ioc-storage | IOCs ready for storage | 3 |

---

### 2.4 Processing Service
**Purpose**: Validates and filters IOCs

**Responsibilities**:
- Validate IOC format (IP/Domain)
- Filter private IP addresses
- Determine IOC type
- Validate source information
- Forward to ranking service

**Validation Rules**:
- IPv4 format validation
- Domain name format validation
- Private IP filtering (10.x.x.x, 172.16-31.x.x, 192.168.x.x, 127.x.x.x, 169.254.x.x)
- Source validation

---

### 2.5 Ranking Service
**Purpose**: Calls external ranking API and assigns severity scores

**Responsibilities**:
- Call external ranking API
- Receive severity scores
- Handle API failures gracefully
- Apply default scoring if API unavailable
- Forward enriched IOCs to storage

**Severity Levels**:
| Score Range | Level |
|------------|-------|
| 80-100 | CRITICAL |
| 60-79 | HIGH |
| 40-59 | MEDIUM |
| 0-39 | LOW |

---

### 2.6 Storage Service
**Purpose**: Stores IOCs in MySQL database

**Responsibilities**:
- Store new IOCs
- Update existing IOCs
- Manage IOC lifecycle
- Update severity scores
- Deactivate IOCs

**Database Operations**:
- Insert new IOC records
- Update existing IOC records
- Query IOCs by various criteria
- Generate analytics

---

### 2.7 Query & Analytics Service
**Purpose**: Provides REST API for querying IOCs and analytics

**Endpoints**:
- `GET /api/v1/query/ioc/{indicator}` - Get specific IOC
- `GET /api/v1/query/ioc/type/{type}` - Get IOCs by type
- `GET /api/v1/query/ioc/source/{source}` - Get IOCs by source
- `GET /api/v1/query/ioc/severity/{threshold}` - Get high severity IOCs
- `GET /api/v1/query/ioc/recent?hours={hours}` - Get recent IOCs
- `GET /api/v1/query/ioc/active` - Get all active IOCs
- `GET /api/v1/query/analytics` - Get system analytics

---

## 3. Data Flow

### Complete Pipeline Flow

```
1. INGESTION PHASE
   ├─ Fetch from AbuseIPDB API
   ├─ Fetch from AlienVault API
   └─ Combine responses

2. EXTRACTION PHASE
   ├─ Parse JSON responses
   ├─ Extract IOCs (IPs & Domains)
   ├─ Normalize format
   └─ Publish to ioc-extraction topic

3. PROCESSING PHASE
   ├─ Consume from ioc-extraction topic
   ├─ Validate IOC format
   ├─ Filter private IPs
   ├─ Determine IOC type
   └─ Publish to ioc-processing topic

4. RANKING PHASE
   ├─ Consume from ioc-processing topic
   ├─ Call external ranking API
   ├─ Receive severity scores
   ├─ Handle API failures
   └─ Publish to ioc-ranking topic

5. STORAGE PHASE
   ├─ Consume from ioc-ranking topic
   ├─ Check for existing IOCs
   ├─ Insert or update database
   ├─ Publish to ioc-storage topic
   └─ Store in MySQL

6. QUERY PHASE
   ├─ Query IOCs by criteria
   ├─ Generate analytics
   └─ Return results via REST API
```

---

## 4. Database Schema

### IOC Table

```sql
CREATE TABLE iocs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    indicator VARCHAR(255) NOT NULL UNIQUE,
    type ENUM('IP_ADDRESS', 'DOMAIN') NOT NULL,
    source VARCHAR(100) NOT NULL,
    severity_score INT NOT NULL DEFAULT 0,
    description VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    report_count INT NOT NULL DEFAULT 0,
    last_reported_by VARCHAR(500),
    INDEX idx_indicator (indicator),
    INDEX idx_type (type),
    INDEX idx_source (source),
    INDEX idx_severity_score (severity_score),
    INDEX idx_created_at (created_at),
    INDEX idx_is_active (is_active)
);
```

---

## 5. External APIs Integration

### 5.1 AbuseIPDB API
**Endpoint**: `https://api.abuseipdb.com/api/v2/check`

**Request Parameters**:
- `ipAddress`: IP address to check
- `maxAgeInDays`: Maximum age of reports (90 days)

**Response Fields**:
- `ipAddress`: The queried IP
- `abuseConfidenceScore`: Confidence score (0-100)
- `totalReports`: Number of reports
- `usageType`: Type of IP usage

---

### 5.2 AlienVault OTX API
**Endpoint**: `https://otx.alienvault.com/api/v1/pulses/subscribed`

**Authentication**: X-OTX-API-KEY header

**Response Structure**:
- `results`: Array of pulses
- `indicators`: Array of IOCs in each pulse
  - `indicator`: The IOC value
  - `type`: Type of indicator (IPv4, domain, etc.)

---

### 5.3 Ranking API
**Endpoint**: Configurable via `ranking.api.url`

**Request Format**:
```json
{
  "indicator": "192.168.1.1",
  "type": "IP_ADDRESS",
  "source": "AbuseIPDB",
  "description": "Threat description"
}
```

**Response Format**:
```json
{
  "indicator": "192.168.1.1",
  "severityScore": 75,
  "riskLevel": "HIGH",
  "recommendation": "Block this IP"
}
```

---

## 6. Configuration

### Application Properties

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/threatflow_db
spring.datasource.username=root
spring.datasource.password=root

# Kafka
spring.kafka.bootstrap-servers=localhost:9092

# External APIs
abuseipdb.api.key=YOUR_KEY
alienvault.api.key=YOUR_KEY
ranking.api.url=http://localhost:8081/api/rank
```

---

## 7. Error Handling & Resilience

### Failure Scenarios

| Scenario | Handling |
|----------|----------|
| API unavailable | Retry with exponential backoff |
| Invalid IOC format | Log warning and skip |
| Database error | Log error and retry |
| Ranking API failure | Use default score (50) |
| Kafka broker down | Queue messages and retry |

---

## 8. Scalability Considerations

1. **Kafka Partitions**: 3 partitions per topic for parallel processing
2. **Consumer Groups**: Multiple consumers can process in parallel
3. **Database Indexing**: Indexes on frequently queried columns
4. **Connection Pooling**: Configured for database and HTTP connections
5. **Async Processing**: Non-blocking API calls using WebClient

---

## 9. Security Considerations

1. **API Keys**: Stored in environment variables
2. **Input Validation**: All IOCs validated before processing
3. **Database Transactions**: Transactional operations for data consistency
4. **Error Messages**: Sensitive information not exposed in responses
5. **Logging**: Comprehensive logging without exposing secrets

---

## 10. Deployment Architecture

```
┌─────────────────────────────────────────────────────┐
│              Docker Container Environment           │
├─────────────────────────────────────────────────────┤
│                                                     │
│  ┌─────────────────────────────────────────────┐   │
│  │  ThreatFlow Spring Boot Application         │   │
│  │  (Microservices & REST APIs)                │   │
│  └─────────────────────────────────────────────┘   │
│                       ▲                             │
│                       │                             │
│  ┌────────────────────┴────────────────────────┐   │
│  │  Apache Kafka Broker (Zookeeper)            │   │
│  └─────────────────────────────────────────────┘   │
│                       ▲                             │
│                       │                             │
│  ┌────────────────────┴────────────────────────┐   │
│  │  MySQL Database Server                      │   │
│  └─────────────────────────────────────────────┘   │
│                                                     │
└─────────────────────────────────────────────────────┘
```

---

## 11. Development Technologies

| Component | Technology |
|-----------|-----------|
| Framework | Spring Boot 3.5.14 |
| Language | Java 17 |
| Build Tool | Maven |
| Message Broker | Apache Kafka |
| Database | MySQL 8.0 |
| HTTP Client | Spring WebClient |
| ORM | Spring Data JPA |
| Serialization | Jackson JSON |
| Logging | SLF4J + Logback |
| Annotations | Project Lombok |

---

## 12. API Response Format

### Success Response
```json
{
  "status": "success",
  "data": { ... },
   "timestamp": "2026-05-01T10:30:00Z"
}
```

### Error Response
```json
{
  "status": "error",
  "message": "Error description",
   "timestamp": "2026-05-01T10:30:00Z"
}
```

---

## 13. Performance Metrics

- **Throughput**: 1000+ IOCs/minute
- **Latency**: <500ms per IOC processing
- **Availability**: 99.9% uptime
- **Storage**: Scalable with database indexing

---

## 14. Future Enhancements

1. Machine learning-based threat scoring
2. Real-time alerting system
3. Integration with SIEM platforms
4. Advanced analytics dashboard
5. Multi-source data fusion
6. Automated threat response
7. Blockchain-based audit trail

---

**Document Version**: 1.0  
**Last Updated**: May 1, 2026  
**Author**: CCP Team - PAF-IAST
