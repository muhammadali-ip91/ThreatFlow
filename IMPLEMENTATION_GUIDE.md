# ThreatFlow Implementation Guide

## Complete Setup and Deployment Instructions

---

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Local Development Setup](#local-development-setup)
3. [Docker Deployment](#docker-deployment)
4. [Configuration](#configuration)
5. [Testing](#testing)
6. [Troubleshooting](#troubleshooting)
7. [Performance Tuning](#performance-tuning)

---

## Prerequisites

### System Requirements

| Component | Version | Notes |
|-----------|---------|-------|
| Java | 17+ | OpenJDK or Oracle JDK |
| Maven | 3.6+ | Build tool |
| MySQL | 8.0+ | Database server |
| Apache Kafka | 3.0+ | Message broker |
| Docker | 20.10+ | Optional, for containerization |
| Docker Compose | 1.29+ | Optional, for orchestration |

### External Services

1. **AbuseIPDB API**
   - Website: https://www.abuseipdb.com/
   - Sign up and get API key
   - Free tier: 1000 requests/day

2. **AlienVault OTX API**
   - Website: https://otx.alienvault.com/
   - Create account and generate API key
   - Free access to threat intelligence

3. **Ranking API** (Optional)
   - Can be mocked or implemented separately
   - Receives IOC data and returns severity scores

---

## Local Development Setup

### Step 1: Install Java

**Ubuntu/Debian**
```bash
sudo apt-get update
sudo apt-get install openjdk-17-jdk
java -version
```

**macOS**
```bash
brew install openjdk@17
java -version
```

**Windows**
- Download from https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
- Install and set JAVA_HOME environment variable

### Step 2: Install Maven

**Ubuntu/Debian**
```bash
sudo apt-get install maven
mvn -version
```

**macOS**
```bash
brew install maven
mvn -version
```

**Windows**
- Download from https://maven.apache.org/download.cgi
- Extract and add to PATH

### Step 3: Install MySQL

**Ubuntu/Debian**
```bash
sudo apt-get install mysql-server
sudo mysql_secure_installation
```

**macOS**
```bash
brew install mysql
mysql.server start
mysql_secure_installation
```

**Windows**
- Download MySQL Community Server from https://dev.mysql.com/downloads/mysql/
- Run installer and follow setup wizard

**Create Database**
```bash
mysql -u root -p
CREATE DATABASE threatflow_db;
CREATE USER 'threatflow'@'localhost' IDENTIFIED BY 'threatflow_password';
GRANT ALL PRIVILEGES ON threatflow_db.* TO 'threatflow'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### Step 4: Install Apache Kafka

**Download Kafka**
```bash
cd ~/Downloads
wget https://archive.apache.org/dist/kafka/3.5.0/kafka_2.13-3.5.0.tgz
tar -xzf kafka_2.13-3.5.0.tgz
mv kafka_2.13-3.5.0 ~/kafka
cd ~/kafka
```

**Start Zookeeper**
```bash
bin/zookeeper-server-start.sh config/zookeeper.properties
```

**Start Kafka Broker** (in new terminal)
```bash
cd ~/kafka
bin/kafka-server-start.sh config/server.properties
```

**Create Kafka Topics**
```bash
bin/kafka-topics.sh --create --topic ioc-extraction --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic ioc-processing --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic ioc-ranking --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic ioc-storage --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

### Step 5: Clone and Build ThreatFlow

```bash
git clone https://github.com/threatflow/threatflow.git
cd ThreatFlow
```

### Step 6: Configure Environment Variables

**Create .env file**
```bash
cat > .env << EOF
ABUSEIPDB_API_KEY=your_abuseipdb_key_here
ALIENVAULT_API_KEY=your_alienvault_key_here
RANKING_API_URL=http://localhost:8081/api/rank
MYSQL_USER=threatflow
MYSQL_PASSWORD=threatflow_password
EOF
```

**Load environment variables**
```bash
source .env
```

### Step 7: Update Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/threatflow_db
spring.datasource.username=threatflow
spring.datasource.password=threatflow_password

# Kafka
spring.kafka.bootstrap-servers=localhost:9092

# External APIs
abuseipdb.api.key=${ABUSEIPDB_API_KEY}
alienvault.api.key=${ALIENVAULT_API_KEY}
ranking.api.url=${RANKING_API_URL}
```

### Step 8: Build the Project

```bash
mvn clean install
```

### Step 9: Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

---

## Docker Deployment

### Option 1: Using Docker Compose (Recommended)

**Prerequisites**
- Docker installed
- Docker Compose installed

**Start All Services**
```bash
docker-compose up -d
```

**Check Status**
```bash
docker-compose ps
```

**View Logs**
```bash
docker-compose logs -f threatflow
```

**Stop Services**
```bash
docker-compose down
```

### Option 2: Manual Docker Build

**Build Image**
```bash
docker build -t threatflow:latest .
```

**Run Container**
```bash
docker run -d \
  --name threatflow \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/threatflow_db \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
  -e ABUSEIPDB_API_KEY=your_key \
  -e ALIENVAULT_API_KEY=your_key \
  threatflow:latest
```

---

## Configuration

### Application Properties Reference

```properties
# ============================================
# Server Configuration
# ============================================
server.port=8080
server.servlet.context-path=/

# ============================================
# Database Configuration
# ============================================
spring.datasource.url=jdbc:mysql://localhost:3306/threatflow_db
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Connection Pool
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.use_sql_comments=true

# ============================================
# Kafka Configuration
# ============================================
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
spring.kafka.producer.acks=all
spring.kafka.producer.retries=3
spring.kafka.consumer.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=threatflow-consumer-group
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.auto-offset-reset=earliest
spring.kafka.consumer.enable-auto-commit=true

# ============================================
# External APIs Configuration
# ============================================
abuseipdb.api.key=${ABUSEIPDB_API_KEY:your_key}
abuseipdb.api.url=https://api.abuseipdb.com/api/v2/check

alienvault.api.key=${ALIENVAULT_API_KEY:your_key}
alienvault.api.url=https://otx.alienvault.com/api/v1/pulses/subscribed

ranking.api.url=${RANKING_API_URL:http://localhost:8081/api/rank}

# ============================================
# Logging Configuration
# ============================================
logging.level.root=INFO
logging.level.com.example.ThreatFlow=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %logger{36} - %msg%n
logging.file.name=logs/threatflow.log
logging.file.max-size=10MB
logging.file.max-history=10
```

---

## Testing

### Unit Tests

```bash
mvn test
```

### Integration Tests

```bash
mvn verify
```

### Test Coverage

```bash
mvn jacoco:report
open target/site/jacoco/index.html
```

### Manual API Testing

**Test Ingestion Endpoint**
```bash
curl -X POST http://localhost:8080/api/v1/ingestion/abuseipdb?ipAddress=192.168.1.1
```

**Test Query Endpoint**
```bash
curl http://localhost:8080/api/v1/query/analytics
```

**Test Health Check**
```bash
curl http://localhost:8080/api/v1/ingestion/health
```

### Using Postman

1. Import the Postman collection from `postman/ThreatFlow.postman_collection.json`
2. Set environment variables
3. Run requests

---

## Troubleshooting

### Issue: Cannot Connect to MySQL

**Error**: `Communications link failure`

**Solution**:
```bash
# Check MySQL is running
sudo service mysql status

# Check connection
mysql -u root -p -h localhost

# Verify credentials in application.properties
```

### Issue: Kafka Connection Failed

**Error**: `org.apache.kafka.common.errors.TimeoutException`

**Solution**:
```bash
# Check Kafka is running
jps | grep Kafka

# Check Zookeeper is running
jps | grep Zookeeper

# Verify bootstrap servers
bin/kafka-broker-api-versions.sh --bootstrap-server localhost:9092
```

### Issue: API Key Invalid

**Error**: `401 Unauthorized`

**Solution**:
```bash
# Verify API keys
echo $ABUSEIPDB_API_KEY
echo $ALIENVAULT_API_KEY

# Update in application.properties
# Test API directly:
curl -H "Key: YOUR_KEY" https://api.abuseipdb.com/api/v2/check?ipAddress=192.168.1.1
```

### Issue: Port Already in Use

**Error**: `Address already in use`

**Solution**:
```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>

# Or use different port
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Issue: Database Connection Pool Exhausted

**Error**: `HikariPool - Connection is not available`

**Solution**:
```properties
# Increase pool size in application.properties
spring.datasource.hikari.maximum-pool-size=30
```

---

## Performance Tuning

### Database Optimization

```sql
-- Add indexes
CREATE INDEX idx_indicator ON iocs(indicator);
CREATE INDEX idx_type ON iocs(type);
CREATE INDEX idx_source ON iocs(source);
CREATE INDEX idx_severity_score ON iocs(severity_score);
CREATE INDEX idx_created_at ON iocs(created_at);
CREATE INDEX idx_is_active ON iocs(is_active);
```

### Kafka Optimization

```properties
# Increase batch size
spring.kafka.producer.batch-size=16384

# Increase linger time
spring.kafka.producer.linger-ms=10

# Compression
spring.kafka.producer.compression-type=snappy
```

### JVM Tuning

```bash
# Set JVM memory
export JAVA_OPTS="-Xms1g -Xmx2g"
mvn spring-boot:run
```

### Connection Pooling

```properties
# HikariCP Configuration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=600000
spring.datasource.hikari.max-lifetime=1800000
```

---

## Monitoring

### Application Metrics

```
GET http://localhost:8080/actuator/metrics
```

### Health Check

```
GET http://localhost:8080/actuator/health
```

### Kafka Consumer Lag

```bash
bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 \
  --group threatflow-consumer-group --describe
```

---

## Deployment Checklist

- [ ] Java 17+ installed
- [ ] Maven 3.6+ installed
- [ ] MySQL 8.0+ running
- [ ] Apache Kafka running
- [ ] API keys obtained
- [ ] Environment variables set
- [ ] Database created
- [ ] Kafka topics created
- [ ] Application built successfully
- [ ] Health checks passing
- [ ] API endpoints tested
- [ ] Logs monitored

---

## Next Steps

1. **Implement Ranking API** - Create your own ranking service
2. **Add Authentication** - Implement Spring Security
3. **Setup Monitoring** - Configure Prometheus and Grafana
4. **Add Caching** - Implement Redis caching
5. **Setup CI/CD** - Configure GitHub Actions or Jenkins
6. **Load Testing** - Perform stress testing with JMeter

---

**Document Version**: 1.0  
**Last Updated**: May 1, 2026
