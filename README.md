# SyncTeam API

A comprehensive team collaboration and management REST API built with Spring Boot 4.0.5, implementing Clean Architecture principles with hexagonal architecture patterns.

## 🚀 Features

### Core Features
- **User Management**: Registration, authentication, and profile management
- **Team Collaboration**: Create, manage, and join teams with role-based access
- **OTP Verification**: Secure verification codes for email and authentication workflows
- **JWT Authentication**: Stateless authentication with access and refresh tokens
- **Email Notifications**: Comprehensive email system for user workflows
- **Real-time Events**: Domain event system for asynchronous processing

### Technical Features
- **Clean Architecture**: Hexagonal architecture with clear separation of concerns
- **CQRS Pattern**: Command Query Responsibility Segregation for optimal performance
- **Domain-Driven Design**: Rich domain models with business logic encapsulation
- **Dual Data Access**: JPA for complex queries, JDBC for performance-critical operations
- **API Documentation**: OpenAPI 3.1 with Swagger UI
- **Docker Support**: Complete containerization with multi-service setup
- **Health Monitoring**: Spring Boot Actuator with custom health checks

## 🛠 Tech Stack

- **Framework**: Spring Boot 4.0.5 (Java 21)
- **Database**: PostgreSQL 16 with custom schema
- **Cache**: Redis 7 for OTP and session storage
- **Security**: Spring Security with JWT authentication
- **Documentation**: SpringDoc OpenAPI 3 with Swagger UI
- **Testing**: JUnit 5, Mockito, Spring Boot Test
- **Build**: Maven 3.9+
- **Containerization**: Docker & Docker Compose
- **Email**: SMTP with Thymeleaf templates

## 📋 Prerequisites

- **Java 21** or higher
- **Maven 3.9+**
- **Docker & Docker Compose** (for containerized setup)
- **PostgreSQL 16** (for local development)
- **Redis 7** (for caching)

## 🚀 Quick Start

### Option 1: Docker Setup (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd sync-team-api
   ```

2. **Start all services with Docker Compose**
   ```bash
   docker-compose up --build -d
   ```

3. **Verify deployment**
   ```bash
   # Check service status
   docker-compose ps
   
   # Test API health
   curl http://localhost:8081/actuator/health
   ```

4. **Access the services**
   - **API Documentation**: http://localhost:8081/swagger-ui.html
   - **API Health**: http://localhost:8081/actuator/health
   - **Database Admin**: http://localhost:5051 (admin@syncteam.com / admin123)

### Option 2: Local Development Setup

1. **Setup Database**
   ```bash
   # Start PostgreSQL (using Docker)
   docker run -d \
     --name syncteam-postgres \
     -e POSTGRES_DB=syncteamdb \
     -e POSTGRES_USER=devadmin \
     -e POSTGRES_PASSWORD=devadmin \
     -p 5432:5432 \
     postgres:16-alpine
   
   # Initialize schema
   psql -h localhost -U devadmin -d syncteamdb -f docker/init-db/01-init-schema.sql
   ```

2. **Setup Redis**
   ```bash
   docker run -d \
     --name syncteam-redis \
     -p 6379:6379 \
     redis:7-alpine redis-server --requirepass devadmin
   ```

3. **Configure Application**
   ```bash
   # Copy and modify application properties
   cp src/main/resources/application.yaml src/main/resources/application-local.yaml
   # Edit database and Redis connections as needed
   ```

4. **Build and Run**
   ```bash
   # Build the application
   mvn clean install
   
   # Run the application
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

## 🏗 Architecture Overview

### Clean Architecture Layers

```
┌─────────────────────────────────────────────────────┐
│                   Controllers                       │
│              (REST, GraphQL, gRPC)                │
├─────────────────────────────────────────────────────┤
│                 Application Layer                   │
│              (Use Cases, Services)                 │
├─────────────────────────────────────────────────────┤
│                  Domain Layer                       │
│           (Entities, Value Objects)                │
├─────────────────────────────────────────────────────┤
│                Infrastructure                       │
│         (Database, Email, Cache, Events)           │
└─────────────────────────────────────────────────────┘
```

### Key Architectural Patterns

- **Hexagonal Architecture**: Ports and adapters for external integrations
- **CQRS**: Separate models for commands and queries
- **Domain-Driven Design**: Rich domain models with business logic
- **Repository Pattern**: Abstract data access with multiple implementations
- **Event-Driven Architecture**: Domain events for asynchronous processing

### Directory Structure

```
src/main/java/com/sync/team/api/
├── core/domain/                 # Domain entities and business logic
│   ├── user/                   # User domain (User, Email, Password, etc.)
│   ├── profile/                # Profile domain (Profile, Bio, Role)
│   ├── team/                   # Team domain (Team, Membership, etc.)
│   ├── otp/                    # OTP domain (Otp, OtpCode, etc.)
│   ├── email/                  # Email domain (EmailMessage, EmailType)
│   └── event/                  # Domain events
├── application/                 # Application services and use cases
│   ├── inbound/                # Use cases and commands/queries
│   ├── outbound/               # Repository and service interfaces
│   └── service/                # Application services
├── adapter/                    # External adapters
│   ├── inbound/               # REST controllers, event handlers
│   └── outbound/              # Database, email, cache implementations
└── infra/                     # Infrastructure configuration
    ├── config/                # Spring configuration
    └── security/              # Security implementation
```

## 📖 API Documentation

### API Endpoints

#### Authentication
- `POST /api/auth/login` - User login with JWT token
- `POST /api/auth/logout` - User logout and token invalidation
- `POST /api/auth/refresh` - Refresh JWT access token

#### User Management
- `POST /api/users/register` - User registration
- `GET /api/user/profile` - Get user profile
- `PUT /api/user/profile` - Update user profile

#### Team Management
- `POST /api/teams` - Create new team
- `GET /api/teams` - List user teams
- `GET /api/teams/explore` - Explore available teams
- `POST /api/teams/{teamId}/join` - Request to join team
- `PUT /api/teams/{teamId}` - Update team details
- `DELETE /api/teams/{teamId}` - Delete team

#### OTP Verification
- `POST /api/otp/generate` - Generate verification code
- `POST /api/otp/verify` - Verify OTP code

### Sample API Usage

#### User Registration
```bash
curl -X POST http://localhost:8081/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe", 
    "username": "johndoe",
    "email": "john.doe@example.com",
    "password": "SecurePassword123!"
  }'
```

#### User Login
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "SecurePassword123!"
  }'
```

#### Create Team (Authenticated)
```bash
curl -X POST http://localhost:8081/api/teams \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "teamName": "Web Development Team",
    "description": "Building modern web applications",
    "maxMembers": 5,
    "tags": "React,Spring Boot,JavaScript,Java"
  }'
```

## 🔧 Configuration

### Environment Variables

#### Database Configuration
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/syncteamdb?currentSchema=syncteam
SPRING_DATASOURCE_USERNAME=devadmin
SPRING_DATASOURCE_PASSWORD=devadmin
```

#### Redis Configuration
```bash
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_PASSWORD=devadmin
```

#### Email Configuration
```bash
SPRING_MAIL_HOST=smtp.gmail.com
SPRING_MAIL_PORT=587
SPRING_MAIL_USERNAME=your-email@gmail.com
SPRING_MAIL_PASSWORD=your-app-password
```

#### JWT Configuration
```bash
JWT_SECRET=your-super-secret-jwt-key-min-256-bits
JWT_EXPIRATION=86400000  # 24 hours in milliseconds
JWT_REFRESH_EXPIRATION=604800000  # 7 days in milliseconds
```

### Application Profiles

- **default**: Local development with embedded database
- **docker**: Docker containerized deployment
- **test**: Testing environment with in-memory database
- **prod**: Production environment with external services

## 🧪 Testing

### Run Tests
```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify

# Run tests with coverage
mvn test jacoco:report
```

### Test Structure
- **Unit Tests**: Domain logic and service layer testing
- **Integration Tests**: Repository and database testing
- **API Tests**: REST endpoint testing with MockMvc
- **Contract Tests**: API contract validation

## 🚀 Deployment

### Docker Production Deployment

1. **Build production image**
   ```bash
   docker build -t syncteam-api:latest .
   ```

2. **Deploy with Docker Compose**
   ```bash
   # Production deployment
   docker-compose -f docker-compose.prod.yml up -d
   ```

3. **Health check**
   ```bash
   curl http://your-domain/actuator/health
   ```

### Database Migration

For production deployments, run database migrations:
```bash
# Apply schema migrations
psql -h your-db-host -U username -d syncteamdb -f docker/init-db/01-init-schema.sql

# Apply data migrations (optional)
psql -h your-db-host -U username -d syncteamdb -f docker/init-db/02-sample-data.sql
```

## 📊 Monitoring & Observability

### Health Checks
- **Application Health**: `GET /actuator/health`
- **Database Health**: `GET /actuator/health/db`
- **Redis Health**: `GET /actuator/health/redis`

### Metrics
- **Application Metrics**: `GET /actuator/metrics`
- **Custom Metrics**: User registrations, team creations, OTP validations
- **Performance Metrics**: Response times, error rates

### Logging
- **Structured Logging**: JSON format for production
- **Log Levels**: Configurable via environment variables
- **Request Tracing**: Request ID tracking for debugging

## 🤝 Contributing

### Development Workflow
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Code Quality Standards
- Follow Clean Architecture principles
- Write comprehensive unit tests (80%+ coverage)
- Use conventional commit messages
- Follow Java naming conventions
- Document public APIs with OpenAPI annotations

### Pre-commit Hooks
```bash
# Install pre-commit hooks
mvn validate

# This will run:
# - Code formatting (Google Java Format)
# - Static analysis (SpotBugs, PMD)
# - Unit tests
# - Integration tests
```

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- **Development Team** - Initial work and feature development
- **Claude Code** - Architecture design and implementation assistance

## 🔗 Related Projects

- [SyncTeam Frontend](../sync-team-web) - React frontend application
- [SyncTeam Mobile](../sync-team-mobile) - React Native mobile app
- [SyncTeam Admin](../sync-team-admin) - Administrative dashboard

## 📞 Support

For support and questions:
- **Documentation**: Check the `/docs` directory
- **Issues**: Create an issue in GitHub
- **API Documentation**: http://localhost:8081/swagger-ui.html
- **Health Status**: http://localhost:8081/actuator/health

---

## 🎯 Next Steps

1. **Setup Development Environment**: Follow the Quick Start guide
2. **Explore API Documentation**: Visit Swagger UI at http://localhost:8081/swagger-ui.html
3. **Read Architecture Guide**: Check `/docs/architecture.md`
4. **Run Sample Requests**: Use the provided curl examples
5. **Contribute**: Follow the Contributing guidelines

**Happy Coding! 🚀**