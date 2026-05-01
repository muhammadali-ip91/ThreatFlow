# ThreatFlow - Threat Intelligence Processing Platform

A distributed microservices-based cybersecurity platform that ingests, processes, ranks, and serves Indicators of Compromise (IOCs) such as IP addresses and domain names.

## Project Overview

**Course**: COMP-370 - Software Construction and Development  
**Institution**: Pak-Austria Fachhochschule (PAF-IAST)  
**Batch**: Fall 2023  
**Semester**: 6th  
**Instructor**: Dr. Malik Nabeel Ahmed Awan  
**Date**: May 1, 2026

---

## Features

✅ **Real-time Data Ingestion** - Fetches threat data from multiple external APIs  
✅ **Event-Driven Architecture** - Uses Apache Kafka for asynchronous communication  
✅ **IOC Extraction & Validation** - Automatically extracts and validates IP addresses and domains  
✅ **Distributed Processing** - Processes IOCs through multiple microservices  
✅ **Severity Ranking** - Integrates external ranking APIs for threat scoring  
✅ **Persistent Storage** - Stores enriched IOCs in MySQL database  
✅ **Query & Analytics** - Provides REST APIs for querying and analytics  
✅ **Scalable Design** - Built for horizontal scaling and high throughput  

---

## System Architecture

### Core Components

1. **Ingestion Service** - Connects to external threat intelligence APIs
2. **Extraction Service** - Parses and extracts IOCs from API responses
3. **Kafka Producer Service** - Publishes IOCs to Kafka topics
4. **Processing Service** - Validates and filters IOCs
5. **Ranking Service** - Calls external ranking API for severity scores
6. **Storage Service** - Stores IOCs in MySQL database
7. **Query Service** - Provides REST API for querying IOCs

### Data Pipeline

```
External APIs → Ingestion → Extraction → Kafka Topics → Processing → 
Ranking → Storage → Database → Query API
```

---

## Prerequisites

### System Requirements
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Apache Kafka 3.0+
- Docker (optional, for containerized deployment)

### External API Keys
- **AbuseIPDB**: API key from https://www.abuseipdb.com/
- **AlienVault OTX**: API key from https://otx.alienvault.com/
- **Ranking API**: URL and credentials for your ranking service

---

## Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/muhammadali-ip91/ThreatFlow
cd ThreatFlow
```

### 2. Configure Environment Variables
```bash
export ABUSEIPDB_API_KEY=your_abuseipdb_key
export ALIENVAULT_API_KEY=your_alienvault_key
export RANKING_API_URL=http://localhost:8081/api/rank
```

### 3. Set Up MySQL Database
```bash
mysql -u root -p
CREATE DATABASE threatflow_db;
USE threatflow_db;
```

### 4. Start Apache Kafka
```bash
# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Start Kafka Broker
bin/kafka-server-start.sh config/server.properties
```

### 5. Build the Project
```bash
mvn clean install
```

### 6. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

---

## API Endpoints

### Ingestion Endpoints

**Fetch from AbuseIPDB**
```
POST /api/v1/ingestion/abuseipdb?ipAddress=192.168.1.1
```

**Fetch from AlienVault**
```
POST /api/v1/ingestion/alienvault
```

**Fetch from All Sources**
```
POST /api/v1/ingestion/all
```

**Health Check**
```
GET /api/v1/ingestion/health
```

### Query Endpoints

**Get Specific IOC**
```
GET /api/v1/query/ioc/{indicator}
```

**Get IOCs by Type**
```
GET /api/v1/query/ioc/type/{type}
```
Types: `IP_ADDRESS`, `DOMAIN`

**Get IOCs by Source**
```
GET /api/v1/query/ioc/source/{source}
```
Sources: `AbuseIPDB`, `AlienVault`

**Get High Severity IOCs**
```
GET /api/v1/query/ioc/severity/{threshold}
```

**Get Recent IOCs**
```
GET /api/v1/query/ioc/recent?hours=24
```

**Get All Active IOCs**
```
GET /api/v1/query/ioc/active
```

**Get Analytics**
```
GET /api/v1/query/analytics
```

**Health Check**
```
GET /api/v1/query/health
```

---

## Configuration

### Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/threatflow_db
spring.datasource.username=root
spring.datasource.password=root

# Kafka Configuration
spring.kafka.bootstrap-servers=localhost:9092

# External APIs
abuseipdb.api.key=YOUR_KEY
abuseipdb.api.url=https://api.abuseipdb.com/api/v2/check
alienvault.api.key=YOUR_KEY
alienvault.api.url=https://otx.alienvault.com/api/v1/pulses/subscribed

# Ranking API
ranking.api.url=http://localhost:8081/api/rank

# Logging
logging.level.root=INFO
logging.level.com.example.ThreatFlow=DEBUG
```

---

## Project Structure

```
ThreatFlow/
├── src/
│   ├── main/
│   │   ├── java/com/example/ThreatFlow/
│   │   │   ├── models/              # Data models (IOC entity)
│   │   │   ├── repositories/        # Database repositories
│   │   │   ├── services/            # Business logic services
│   │   │   ├── controllers/         # REST API controllers
│   │   │   ├── kafka/               # Kafka producer/consumer
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── dto/                 # Data transfer objects
│   │   │   ├── utils/               # Utility classes
│   │   │   └── ThreatFlowApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── templates/
│   │       └── static/
│   └── test/
│       └── java/com/example/ThreatFlow/
├── pom.xml                          # Maven configuration
├── ARCHITECTURE.md                  # System architecture documentation
├── README.md                        # This file
└── HELP.md                         # Additional help
```

---

## Key Classes

### Models
- **IOC.java** - Indicator of Compromise entity

### Services
- **IngestionService.java** - Fetches data from external APIs
- **ExtractionService.java** - Extracts IOCs from API responses
- **ProcessingService.java** - Validates and filters IOCs
- **RankingService.java** - Ranks IOCs by severity
- **StorageService.java** - Stores IOCs in database

### Controllers
- **IngestionController.java** - Ingestion API endpoints
- **QueryController.java** - Query and analytics endpoints

### Kafka
- **KafkaProducerService.java** - Publishes messages to Kafka
- **KafkaConsumerService.java** - Consumes messages from Kafka

### Configuration
- **KafkaConfig.java** - Kafka configuration and topic setup

---

## Data Models

### IOC Entity
```java
@Entity
@Table(name = "iocs")
public class IOC {
    Long id;
    String indicator;              // IP or domain
    IOCType type;                  // IP_ADDRESS or DOMAIN
    String source;                 // AbuseIPDB or AlienVault
    Integer severityScore;         // 0-100
    String description;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    Boolean isActive;
    Integer reportCount;
    String lastReportedBy;
}
```

---

## Kafka Topics

| Topic | Purpose | Partitions |
|-------|---------|-----------|
| ioc-extraction | Raw extracted IOCs | 3 |
| ioc-processing | Validated IOCs | 3 |
| ioc-ranking | IOCs ready for ranking | 3 |
| ioc-storage | IOCs ready for storage | 3 |

---

## Testing

### Run Tests
```bash
mvn test
```

### Test Coverage
```bash
mvn jacoco:report
```

### Integration Tests
```bash
mvn verify
```

---

## Deployment

### Docker Deployment

**Build Docker Image**
```bash
mvn clean install
docker build -t threatflow:latest .
```

**Run with Docker Compose**
```bash
docker-compose up -d
```

### Kubernetes Deployment

```bash
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
```

---

## Monitoring & Logging

### Log Levels
- **DEBUG**: Detailed information for debugging
- **INFO**: General informational messages
- **WARN**: Warning messages
- **ERROR**: Error messages

### Log Location
```
logs/threatflow.log
```

### Metrics
- Application metrics available at `/actuator/metrics`
- Health check at `/actuator/health`

---

## Performance Optimization

1. **Database Indexing** - Indexes on frequently queried columns
2. **Connection Pooling** - HikariCP for database connections
3. **Kafka Partitioning** - Multiple partitions for parallel processing
4. **Async Processing** - Non-blocking API calls
5. **Caching** - Implement caching for frequently accessed data

---

## Troubleshooting

### Issue: Kafka Connection Failed
**Solution**: Ensure Kafka broker is running on `localhost:9092`

### Issue: Database Connection Error
**Solution**: Check MySQL credentials and database existence

### Issue: API Key Invalid
**Solution**: Verify API keys in environment variables

### Issue: IOCs Not Processing
**Solution**: Check Kafka consumer logs and verify topic creation

---

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

---

## Support

For issues, questions, or suggestions:
- Create an issue on GitHub
- Contact: Dr. Malik Nabeel Ahmed Awan
- Institution: Pak-Austria Fachhochschule (PAF-IAST)

---

## References

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [AbuseIPDB API](https://www.abuseipdb.com/api)
- [AlienVault OTX API](https://otx.alienvault.com/api)
- [MySQL Documentation](https://dev.mysql.com/doc/)

---

## Acknowledgments

- PAF-IAST Faculty and Staff
- Spring Boot Community
- Apache Kafka Community
- Open Source Contributors

---

**Version**: 1.0  
**Last Updated**: May 1, 2026  
**Status**: Active Development
