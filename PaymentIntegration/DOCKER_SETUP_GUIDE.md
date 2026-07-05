# Docker Setup Guide for Payment Integration

## Overview
This guide explains how to build and run the Payment Integration application using Docker and Docker Compose.

## Prerequisites
- Docker Desktop installed (Windows/Mac) or Docker Engine (Linux)
- Docker Compose (included with Docker Desktop)
- Git (optional, for version control)

## File Structure
```
paymentIntegration/
├── Dockerfile                 # Multi-stage Docker build configuration
├── docker-compose.yml         # Orchestration of services
├── .dockerignore              # Files to exclude from Docker build context
├── pom.xml                    # Maven configuration
├── src/                       # Source code
└── application.properties     # Spring Boot application configuration
```

## Quick Start

### Option 1: Using Docker Compose (Recommended)

#### 1. Build and Run All Services
From the project root directory, run:

```bash
docker-compose up -d
```

This will:
- Build the Payment Integration application
- Start a MySQL 8.0 database
- Start the Payment Integration application on port 8087
- Create a shared network between services

#### 2. Verify Services are Running
```bash
docker-compose ps
```

Expected output:
```
NAME                        STATUS              PORTS
payment-mysql-db           Up (healthy)        3306/tcp
payment-integration-app    Up (healthy)        0.0.0.0:8087->8087/tcp
```

#### 3. Access the Application
- **Swagger UI**: http://localhost:8087/swagger-ui.html
- **API Docs**: http://localhost:8087/v3/api-docs
- **Actuator Health**: http://localhost:8087/actuator/health

#### 4. Stop Services
```bash
docker-compose down
```

To also remove volumes (database data):
```bash
docker-compose down -v
```

---

### Option 2: Manual Docker Build and Run

#### 1. Build the Docker Image
```bash
docker build -t payment-integration:latest .
```

#### 2. Start MySQL Container
```bash
docker run -d \
  --name payment-mysql-db \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=mydb \
  -p 3306:3306 \
  mysql:8.0
```

#### 3. Run the Payment Integration Container
```bash
docker run -d \
  --name payment-integration-app \
  --link payment-mysql-db:mysql-db \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://payment-mysql-db:3306/mydb?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=root \
  -p 8087:8087 \
  payment-integration:latest
```

---

## Configuration

### Environment Variables
You can override application properties using environment variables:

| Variable | Default | Purpose |
|----------|---------|---------|
| `SPRING_DATASOURCE_URL` | jdbc:mysql://mysql-db:3306/mydb | Database URL |
| `SPRING_DATASOURCE_USERNAME` | root | Database username |
| `SPRING_DATASOURCE_PASSWORD` | root | Database password |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | update | Hibernate schema generation |
| `SERVER_PORT` | 8087 | Application port |
| `RAZORPAY_API_KEY` | (from properties) | Razorpay API key |
| `RAZORPAY_API_SECRET` | (from properties) | Razorpay API secret |

### Using a .env File
Create a `.env` file in the project root:

```env
RAZORPAY_API_KEY=your_api_key_here
RAZORPAY_API_SECRET=your_api_secret_here
MYSQL_ROOT_PASSWORD=your_secure_password
```

Then run:
```bash
docker-compose up -d
```

---

## Common Commands

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f payment-integration-app
docker-compose logs -f mysql-db

# Last 100 lines
docker-compose logs --tail=100
```

### Access Database
```bash
# Connect to MySQL container
docker exec -it payment-mysql-db mysql -u root -p

# Enter password: root
```

### Rebuild After Code Changes
```bash
docker-compose up -d --build
```

### Remove Images and Containers
```bash
# Stop and remove services
docker-compose down

# Remove image
docker rmi payment-integration:latest

# Remove dangling images
docker image prune -f
```

---

## Troubleshooting

### Application fails to connect to database
- **Issue**: Connection refused error
- **Solution**: Wait for MySQL to start (health check timeout). The `depends_on` with health check ensures proper startup order.

### Port 8087 already in use
- **Solution**: Change the port mapping in docker-compose.yml:
  ```yaml
  ports:
    - "8088:8087"  # Maps host port 8088 to container port 8087
  ```

### Database data not persisting
- **Issue**: Data lost after `docker-compose down`
- **Solution**: The `mysql-data` volume persists data. Only lost when using `docker-compose down -v`

### Out of memory
- **Solution**: Increase Docker's memory allocation:
  - Docker Desktop: Preferences → Resources → Memory
  - Or add limits to docker-compose.yml:
    ```yaml
    services:
      payment-app:
        mem_limit: 1g
    ```

### SSL Certificate Errors
- **Issue**: SSL issues with MySQL
- **Solution**: Already handled in docker-compose.yml with `allowPublicKeyRetrieval=true&useSSL=false`

---

## Production Considerations

### Security
1. Change default passwords:
   - MySQL root password
   - Razorpay credentials (use secrets management)

2. Use Docker secrets for sensitive data:
   ```yaml
   secrets:
     db_password:
       file: ./db_password.txt
   ```

3. Use environment-specific configurations

### Performance
1. Set appropriate resource limits
2. Use production-grade base images
3. Implement caching in Dockerfile for dependencies
4. Consider using Alpine Linux for smaller image size

### Monitoring
1. Keep actuator endpoints for health checks
2. Integrate with monitoring services (Prometheus, Grafana)
3. Centralize logs (ELK stack, Splunk)

### Database
1. Use managed database services in cloud (AWS RDS, Azure Database)
2. Implement regular backups
3. Use environment-specific database configurations

---

## Docker Image Details

### Image Information
- **Base Image (Build)**: maven:3.9.5-eclipse-temurin-17
- **Base Image (Runtime)**: eclipse-temurin:17-jre-alpine
- **Image Size**: ~200MB (optimized with multi-stage build)
- **Java Version**: OpenJDK 17

### Multi-Stage Build Benefits
- Reduces final image size by excluding build tools
- Faster deployment
- More secure (no Maven/build tools in runtime)

---

## First Time Setup Checklist

- [ ] Install Docker Desktop
- [ ] Clone/Download project
- [ ] Navigate to project root directory
- [ ] Run `docker-compose up -d`
- [ ] Wait 60 seconds for startup
- [ ] Access http://localhost:8087/swagger-ui.html
- [ ] Test API endpoints
- [ ] Verify database connection in logs: `docker-compose logs payment-integration-app`

---

## Additional Resources

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot Docker Guide](https://spring.io/guides/gs/spring-boot-docker/)
- [MySQL Docker Image](https://hub.docker.com/_/mysql/)

---

## Support

For issues or questions:
1. Check the Troubleshooting section above
2. Review Docker Compose logs: `docker-compose logs -f`
3. Verify service health: `docker-compose ps`
4. Check application logs within container

