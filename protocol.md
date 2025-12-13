# Development Protocol - MediaRating Project

## Link to Git Repository: https://github.com/elenaDord/MRP.git

## 1. Project Overview

### Purpose
MediaRating is a REST API application for managing and rating media content (movies, series, games). Users can register, authenticate, create media entries, rate media, and maintain favorites lists.

### Technology Stack
- **Language**: Java 24 (with preview features enabled)
- **Web Server**: Java built-in HttpServer (com.sun.net.httpserver)
- **Database**: PostgreSQL (running on port 5433)
- **JSON Processing**: Jackson Databind 2.16.1
- **Password Security**: BCrypt (at.favre.lib) with cost factor 12
- **UUID Generation**: UUID Creator 5.3.3 (for UUID v7 support)
- **JDBC Driver**: PostgreSQL 42.7.1
- **Build Tool**: Maven
- **API Testing**: Postman collection included

---

## 2. Architecture & Technical Decisions

### 2.1 Three-Layer Architecture

The application follows a clean separation of concerns with three distinct layers:

**Controller Layer** (`org.example.controller`)
- `AuthController`: Handles authentication endpoints (/register, /login)
- `MediaController`: Handles media CRUD operations with authentication
- Implements HttpHandler interface for request routing
- Manages HTTP request/response flow and exception handling

**Service Layer** (`org.example.service`)
- `AuthService`: Business logic for user registration, login, token validation
- `MediaService`: Business logic for media CRUD operations
- Contains input validation and authorization logic
- Coordinates between controllers and repositories

**Data Access Layer** (`org.example.dataAccess`)
- `Database`: Singleton pattern for connection management
- `UserAuthRepository`: User and authentication token persistence
- `MediaRepository`: Media entry, rating, and favorites persistence
- Uses prepared statements to prevent SQL injection

### 2.2 Key Technical Decisions

**Database Connection Management**
- Singleton pattern ensures single shared connection across the application
- Automatic reconnection on connection loss
- Thread-safe getInstance() with synchronized keyword
- Connection state checking before each query

**Authentication System**
- Token-based authentication using UUID v7
- BCrypt password hashing with cost factor 12 for security
- Bearer token in Authorization header
- Token validation on all protected endpoints

**JSON Processing**
- Jackson for serialization/deserialization
- Custom JsonHelper utility for consistent error responses
- Type-safe DTO pattern for requests and responses

**Database Design**
- Prepared statements throughout (SQL injection prevention)
- UUID primary keys
- Foreign key relationships for data integrity

---

## 3. Development Phases & Time Estimates

### Phase 1: Database Layer Setup (6 hours)
- Database connection singleton implementation
- Generic query/update/insert methods
- Prepared statement parameter binding
- Connection state management and auto-reconnect
- Testing database connectivity with PostgreSQL

### Phase 2: Authentication System (10 hours)
- User entity and DTOs (LoginRequest, RegistrationRequest, responses)
- UserAuthRepository for database operations
- AuthService with input validation
- BCrypt password hashing integration
- Token generation and validation logic
- AuthController with /register and /login endpoints
- Exception handling (InvalidCredentialsException, InvalidInputException)

### Phase 3: Media CRUD Operations (15 hours)
- MediaEntry, Rating, Favourite entities
- Genre and MediaType enums
- MediaRepository implementation
- MediaService with authorization checks
- MediaController with create/read/update/delete endpoints
- URL pattern matching for UUID extraction
- Ownership validation for update/delete operations

### Phase 5: Testing & Documentation (4 hours)
- Postman collection creation and testing
- Manual API endpoint validation
- Error scenario testing
- Documentation updates

**Total Estimated Development Time: 30 hours**

---

## 4. Unit Test Coverage

### Current State
**No unit tests are currently implemented** in the project.

---

## 5. Documentation & References

### Available Documentation
- **Postman Collection**: `MRP.postman_collection.json` contains API endpoint examples and test requests
- **Git History**: Provides detailed commit-by-commit development timeline (as specified, not duplicated here)


### API Endpoints

**Authentication** (Public)
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login

**Media** (Protected - requires Bearer token)
- `POST /api/media/create` - Create media entry
- `GET /api/media/read` - Read user's media entries
- `PUT /api/media/update/{mediaId}` - Update media entry
- `DELETE /api/media/delete/{mediaId}` - Delete media entry

---
Feedback: Zu erst ein Controller der Methoden unterscheidet
Java web Token
server.createcontext
eine abstrakte Klasse Exception(customException), davon erben die einzelnen customExceptions und im Handler wird dann nur die abstrakte KLasse abgefangen(damit auch alle die davon erben
