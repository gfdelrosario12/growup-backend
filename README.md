# Grow Up Backend - Aquaponics System Management

A comprehensive Spring Boot REST API for monitoring and managing aquaponics systems with real-time sensor data analytics, water quality scoring, and intelligent alert systems.

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Deployment](#deployment)
- [Configuration](#configuration)
- [Monitoring](#monitoring)
- [Security](#security)
- [Troubleshooting](#troubleshooting)

## ✨ Features

### Sensor Data Management
- Real-time water temperature, pH level, and air humidity monitoring
- Water level and flow rate tracking
- Light level and air pressure monitoring
- Automatic timestamp initialization

### Analytics & Scoring
- **Water Quality Score (0-100)**: Intelligent scoring based on multiple parameters
- **Health Status**: Excellent / Good / Warning / Critical classifications
- **Alert System**: Multi-parameter alert tracking
  - pH alerts (6.5-7.5 optimal range)
  - Temperature alerts (20-26°C optimal range)
  - Humidity alerts (40-90% optimal range)
  - Water level alerts (20-80% safe range)
  - Water flow alerts (0.5-2.0 L/min optimal range)

### Time-Range Queries
- Last 24 hours, 7 days, 30 days data retrieval
- Custom date range queries with pagination
- Alert status filtering (NORMAL, ATTENTION, CRITICAL)
- Time-series data sorted for chart visualization

### Pagination & Performance
- Configurable page size and offset
- Optimized database queries
- Latest reading caching (30-second TTL)
- Ascending/descending sort options

## 🛠 Tech Stack

- **Backend**: Spring Boot 3.x
- **Language**: Java 21
- **Database**: PostgreSQL (Neon)
- **Message Broker**: Eclipse Mosquitto (MQTT)
- **Containerization**: Docker & Docker Compose
- **Build Tool**: Maven 3.9.6
- **ORM**: Hibernate JPA
- **Web Framework**: Spring Web MVC

## 📁 Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/growup/backend/
│   │   │   ├── models/
│   │   │   │   └── SensorReading.java
│   │   │   ├── repositories/
│   │   │   │   └── SensorReadingRepository.java
│   │   │   ├── services/
│   │   │   │   └── SensorReadingService.java
│   │   │   ├── controllers/
│   │   │   │   └── SensorReadingController.java
│   │   │   └── Application.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-prod.properties
│   └── test/
├── Dockerfile
├── docker-compose.yml
├── .env.production
├── .dockerignore
├── pom.xml
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.9.6 or higher
- Docker & Docker Compose (for containerized deployment)
- PostgreSQL Neon account (free at https://neon.tech)
- Git

### Local Development Setup

#### 1. Clone Repository
```bash
git clone <repository-url>
cd backend
```

#### 2. Configure Application Properties
```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Edit `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/growup
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

#### 3. Build with Maven
```bash
mvn clean install
```

#### 4. Run Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Docker Setup (Recommended)

#### 1. Setup PostgreSQL Neon Database

1. Create account at https://neon.tech
2. Create a new project and database
3. Copy the connection string in format: `postgresql://user:password@ep-xxxxx.us-east-1.neon.tech/dbname`

#### 2. Using Docker Compose
```bash
# Copy production environment file
cp .env.production .env

# Edit environment variables with your Neon connection details
nano .env
```

Update the following in `.env`:
- `SPRING_DATASOURCE_URL`: Your Neon PostgreSQL connection string
- `DB_USERNAME`: PostgreSQL username from Neon
- `DB_PASSWORD`: PostgreSQL password from Neon
- `JWT_SECRET`: Generate with `openssl rand -base64 32`
- `MQTT_USERNAME` and `MQTT_PASSWORD`: MQTT broker credentials

#### 3. Build and Start Services
```bash
docker-compose up -d
```

#### 4. Verify Services
```bash
# Check running containers
docker-compose ps

# View application logs
docker-compose logs -f app

# Test health endpoint
curl http://localhost:8080/actuator/health
```

#### 5. Stop Services
```bash
docker-compose down
```

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api/sensor-readings
```

### Health Check Endpoints

#### 1. Basic Health Check
**GET** `/api/health`

Response:
```json
{
  "status": "UP",
  "timestamp": "2026-03-03T12:00:00",
  "message": "System is up"
}
```

#### 2. Detailed Health Check
**GET** `/api/health/detailed`

Response includes details of all health indicators (database, MQTT, etc.):
```json
{
  "status": "UP",
  "timestamp": "2026-03-03T12:00:00",
  "details": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "result": 1
      }
    },
    "mqtt": {
      "status": "UP"
    }
  }
}
```

#### 3. Kubernetes Liveness Probe
**GET** `/api/health/live`

Returns immediately if application process is running.

#### 4. Kubernetes Readiness Probe
**GET** `/api/health/ready`

Returns UP if application is ready to accept traffic, checks database and MQTT connectivity.

### 1. Save New Sensor Reading
**POST** `/api/sensor-readings`

Request Body:
```json
{
  "waterTemp": 24.5,
  "phLevel": 7.0,
  "airTemp": 28.0,
  "lightLevel": 6500,
  "humidity": 65,
  "airPressure": 1013,
  "waterLevel": 75,
  "waterFlow": 1.5,
  "timestamp": "2026-03-03T12:00:00"
}
```

Response:
```json
{
  "id": 1,
  "waterTemp": 24.5,
  "phLevel": 7.0,
  "waterQualityScore": 100.0,
  "healthStatus": "Excellent",
  "phAlert": false,
  "temperatureAlert": false,
  "humidityAlert": false,
  "waterLevelAlert": false,
  "waterFlowAlert": false,
  "overallStatus": "NORMAL",
  "timestamp": "2026-03-03T12:00:00"
}
```

### 2. Get All Readings (Paginated)
**GET** `/api/sensor-readings?page=0&size=50`

Query Parameters:
- `page` (default: 0) - Page number
- `size` (default: 50) - Results per page

### 3. Get Latest Reading
**GET** `/api/sensor-readings/latest`

Response: Single SensorReading object or 204 No Content

### 4. Get Last 24 Hours
**GET** `/api/sensor-readings/last-24h`

Returns data sorted ascending (oldest → newest) relative to latest DB timestamp.

### 5. Get Last 7 Days
**GET** `/api/sensor-readings/last-7d`

### 6. Get Last 30 Days
**GET** `/api/sensor-readings/last-30d`

### 7. Get Last N Hours (Generic)
**GET** `/api/sensor-readings/last-hours?hours=12`

Query Parameters:
- `hours` (required) - Number of hours to retrieve (must be > 0)

### 8. Get by Date Range (Paginated)
**GET** `/api/sensor-readings/range?start=2026-03-01T00:00:00&end=2026-03-02T23:59:59&page=0&size=50`

Query Parameters:
- `start` (required) - Start datetime (ISO format: YYYY-MM-DDTHH:MM:SS)
- `end` (required) - End datetime (ISO format: YYYY-MM-DDTHH:MM:SS)
- `page` (default: 0) - Page number
- `size` (default: 50) - Results per page

### 9. Get by Alert Status
**GET** `/api/sensor-readings/alerts?status=ATTENTION`

Query Parameters:
- `status` (required) - One of: NORMAL, ATTENTION, CRITICAL

Response includes alert types being tracked.

## 🌍 Deployment

### DigitalOcean Deployment

#### Prerequisites
- DigitalOcean Droplet (1GB RAM minimum)
- Docker and Docker Compose installed
- SSH access to droplet
- PostgreSQL Neon account
- Domain name (optional, for SSL/TLS)

#### Quick Deployment

##### 1. Connect to Droplet
```bash
ssh root@your_droplet_ip
```

##### 2. Clone Repository
```bash
cd /var/www
git clone <your-repo-url> growup-backend
cd growup-backend
```

##### 3. Configure Environment
```bash
cp .env.production .env
nano .env  # Edit with production values
```

Update with your PostgreSQL Neon details:
- `SPRING_DATASOURCE_URL`: Connection string from Neon console
- `DB_USERNAME`: PostgreSQL username
- `DB_PASSWORD`: PostgreSQL password
- `JWT_SECRET`: Generate with `openssl rand -base64 32`
- `MQTT_USERNAME` and `MQTT_PASSWORD`: MQTT broker credentials

##### 4. Deploy
```bash
docker-compose up -d
```

##### 5. Verify
```bash
docker-compose ps
docker-compose logs -f app
curl http://localhost:8080/actuator/health
```

### Nginx Reverse Proxy Setup

#### 1. Install Nginx
```bash
apt-get update
apt-get install -y nginx certbot python3-certbot-nginx
```

#### 2. Create Nginx Configuration
Create `/etc/nginx/sites-available/growup-backend`:

```nginx
upstream growup_backend {
    server app:8080;
}

server {
    listen 80;
    server_name your-domain.com www.your-domain.com;

    client_max_body_size 100M;

    location / {
        proxy_pass http://growup_backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    location /api/sensor-readings {
        proxy_pass http://growup_backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_buffering off;
    }
}
```

#### 3. Enable Configuration
```bash
ln -s /etc/nginx/sites-available/growup-backend /etc/nginx/sites-enabled/
nginx -t
systemctl restart nginx
```

#### 4. Setup SSL Certificate
```bash
certbot --nginx -d your-domain.com -d www.your-domain.com
```

## ⚙️ Configuration

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | postgresql://localhost:5432/growup | PostgreSQL Neon connection string |
| `SPRING_DATASOURCE_USERNAME` | postgres | Database username |
| `SPRING_DATASOURCE_PASSWORD` | password | Database password |
| `SPRING_DATASOURCE_DRIVER_CLASS_NAME` | org.postgresql.Driver | PostgreSQL driver |
| `SPRING_JPA_DATABASE_PLATFORM` | org.hibernate.dialect.PostgreSQLDialect | Hibernate dialect |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | update | Hibernate DDL strategy |
| `MQTT_BROKER_URL` | tcp://mosquitto:1883 | MQTT broker address |
| `MQTT_USERNAME` | - | MQTT username |
| `MQTT_PASSWORD` | - | MQTT password |
| `JWT_SECRET` | - | JWT signing secret |
| `JWT_EXPIRATION` | 86400000 | JWT token expiration (ms) |
| `SERVER_PORT` | 8080 | Application port |
| `SPRING_PROFILES_ACTIVE` | prod | Spring profile |

### PostgreSQL Neon Setup

1. **Create Neon Account**
   - Visit https://neon.tech
   - Sign up with GitHub or email

2. **Create Project**
   - Create new project
   - Default PostgreSQL version is automatically selected
   - Free tier includes up to 3 projects

3. **Get Connection String**
   - Go to Connection details
   - Copy the connection string in format: `postgresql://user:password@ep-xxxxx.region.neon.tech/dbname`
   - Use this in `SPRING_DATASOURCE_URL`

4. **Auto Schema Creation**
   - Hiberniate DDL is set to `update` by default
   - Tables are automatically created on first run
   - For production, consider changing to `validate` after initial setup

### Database Backup (Neon)

Neon includes automated backups on free tier:
- 7-day backup retention
- Point-in-time recovery available

For additional backups, use pg_dump:
```bash
pg_dump postgresql://user:password@ep-xxxxx.region.neon.tech/dbname > backup.sql
```

## 📊 Monitoring

### View Logs

```bash
# Application logs
docker-compose logs -f app

# MQTT logs
docker-compose logs -f mosquitto

# All services
docker-compose logs -f
```

### System Resource Usage
```bash
docker stats
```

### Health Check
```bash
curl http://localhost:8080/actuator/health
```

### Neon Database Monitoring

1. **Via Neon Console**
   - Login to https://console.neon.tech
   - View query performance
   - Monitor storage usage
   - Check backup history

2. **Direct Query Monitoring**
   ```sql
   -- Connect to Neon database
   SELECT * FROM pg_stat_statements ORDER BY mean_exec_time DESC LIMIT 10;
   ```

## 🔒 Security

### Best Practices

1. **Change Default Credentials**
   - PostgreSQL password (generate strong password)
   - MQTT broker credentials
   - JWT secret (generate: `openssl rand -base64 32`)

2. **PostgreSQL Neon Security**
   - Use strong passwords for database users
   - Enable SSL for all connections (default in Neon)
   - Restrict IP access if needed (Neon Pro)
   - Regularly rotate database credentials

3. **Firewall Configuration**
   ```bash
   ufw allow 22/tcp    # SSH
   ufw allow 80/tcp    # HTTP
   ufw allow 443/tcp   # HTTPS
   ufw allow 1883/tcp  # MQTT (if exposed)
   ufw enable
   ```

4. **Enable SSL/TLS**
   - Use Certbot for automatic certificate management
   - Redirect HTTP to HTTPS

5. **Regular Updates**
   ```bash
   apt-get update
   apt-get upgrade -y
   docker image prune
   ```

6. **Backup Strategy**
   - Neon provides automated backups (7-day retention)
   - For additional protection, export backups to external storage
   - Test backup restoration regularly

### Running as Non-Root User

Dockerfile automatically creates `appuser` (UID 1000) for security.

## 🐛 Troubleshooting

### Application Won't Start

```bash
# Check logs
docker-compose logs app

# Verify configuration
cat .env

# Check port availability
lsof -i :8080
```

### Database Connection Issues

```bash
# Verify connection string format
echo $SPRING_DATASOURCE_URL

# Test PostgreSQL connection directly
psql postgresql://user:password@ep-xxxxx.region.neon.tech/dbname -c "SELECT 1"

# Check if Neon database is active
# Login to https://console.neon.tech and verify project status
```

### Port Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill process
kill -9 <PID>

# Or use different port
docker-compose down
# Edit docker-compose.yml and change port
docker-compose up -d
```

### MQTT Connection Failed

```bash
# Check Mosquitto service
docker-compose logs mosquitto

# Verify broker is accessible
telnet mosquitto 1883

# Check credentials
docker-compose exec mosquitto mosquitto_sub -h localhost -u ${MQTT_USERNAME} -P ${MQTT_PASSWORD} -t "#"
```

### High Memory Usage

Increase JVM memory in `docker-compose.yml`:

```yaml
environment:
  JAVA_OPTS: "-Xms256m -Xmx512m"
```

### Database Performance Issues

1. **Add Indexes in Neon**
   ```sql
   CREATE INDEX idx_timestamp ON sensor_readings(timestamp);
   CREATE INDEX idx_overall_status ON sensor_readings(overall_status);
   ```

2. **Analyze Query Performance**
   ```sql
   EXPLAIN ANALYZE SELECT * FROM sensor_readings 
   WHERE timestamp > NOW() - INTERVAL '24 hours';
   ```

3. **Monitor Neon Performance**
   - Use Neon Console to view query insights
   - Check slow query logs
   - Optimize frequently used queries

4. **Adjust Connection Pool**
   Update in `application.properties`:
   ```properties
   spring.datasource.hikari.maximum-pool-size=20
   spring.datasource.hikari.minimum-idle=5
   ```

## 📈 Performance Optimization

1. **Enable Query Caching**
   ```properties
   spring.jpa.properties.hibernate.generate_statistics=false
   ```

2. **Use Connection Pooling**
   - HikariCP is enabled by default
   - Tune pool size based on workload

3. **Implement Redis Caching** for frequently accessed data
   - Cache latest readings
   - Cache aggregated statistics

4. **Database Query Optimization**
   - Ensure proper indexing on timestamp column
   - Use pagination for large result sets
   - Monitor slow query logs in Neon Console

## 📝 License

This project is proprietary and confidential.

## 👥 Support

For issues or questions:
1. Check the Troubleshooting section
2. Review application logs
3. Check Neon console for database issues
4. Contact the development team

## 🔄 Updating the Application

```bash
# Pull latest changes
cd /var/www/growup-backend
git pull origin main

# Rebuild and restart
docker-compose up -d --build

# Verify deployment
docker-compose ps
docker-compose logs -f app
```

## 📅 Changelog

### Version 1.0.0
- Initial release with sensor reading management
- Water quality scoring system
- Alert detection and filtering
- Time-range query support
- Docker containerization with Neon PostgreSQL
- DigitalOcean deployment guide

---

**Last Updated**: 2024
**Maintainers**: Development Team
