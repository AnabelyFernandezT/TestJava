## SOLID Principles Implementation

### 1. Single Responsibility Principle (SRP)
- **Entities**: Only handle data structure and persistence logic
- **Services**: Only handle business logic
- **Controllers**: Only handle HTTP request/response
- **Mappers**: Only handle DTO ↔ Entity conversion
- **Exception Handlers**: Only handle error responses

### 2. Open/Closed Principle (OCP)
- Services are implemented via interfaces, open for extension
- New exception handlers can be added without modifying existing ones
- New features can be added by implementing interfaces

### 3. Liskov Substitution Principle (LSP)
- All entities extend `BaseEntity` and can be used interchangeably
- Service implementations can be replaced with other implementations of the same interface

### 4. Interface Segregation Principle (ISP)
- Repositories only expose needed methods
- Service interfaces are focused and specific
- No client is forced to depend on methods it doesn't use

### 5. Dependency Inversion Principle (DIP)
- Controllers depend on `UserService` interface, not implementation
- High-level modules (controllers) don't depend on low-level modules (repositories)
- Both depend on abstractions (interfaces)

## Project Structure

```
src/main/java/com/test/trestproject/
├── Main.java                                    # Application entry point
├── application/                                 # Application layer
│   ├── dto/                                    # Data Transfer Objects
│   │   ├── CreateUserRequest.java
│   │   ├── UpdateUserRequest.java
│   │   └── UserDTO.java
│   ├── mapper/                                 # Entity-DTO mappers
│   │   └── UserMapper.java
│   └── service/                                # Service layer
│       ├── UserService.java                    # Service interface
│       └── impl/
│           └── UserServiceImpl.java            # Service implementation
├── domain/                                      # Domain layer
│   ├── entity/                                 # JPA entities
│   │   ├── BaseEntity.java
│   │   └── User.java
│   └── repository/                             # Data access layer
│       └── UserRepository.java
├── infrastructure/                              # Infrastructure layer
│   ├── config/                                 # Configuration
│   │   └── OpenApiConfig.java
│   └── exception/                              # Exception handling
│       ├── ErrorResponse.java
│       ├── GlobalExceptionHandler.java
│       ├── ResourceAlreadyExistsException.java
│       └── ResourceNotFoundException.java
└── presentation/                                # Presentation layer
    └── controller/                             # REST controllers
        └── UserController.java
```
### Presentation Layer
- **Controllers**: REST API endpoints

## API Endpoints

### Customer Management
- `POST /api/v1/customers` - Create a new customer
- `GET /api/v1/customers` - Get all customers
- `GET /api/v1/customers/{id}` - Get customer by ID
- `PUT /api/v1/customers/{id}` - Update customer
- `DELETE /api/v1/customers/{id}` - Delete customer

### Account Management
- `POST /api/v1/accounts` - Create a new account
- `GET /api/v1/accounts` - Get all accounts
- `GET /api/v1/accounts/{id}` - Get account by ID
- `GET /api/v1/accounts/customer/{customerId}` - Get accounts by customer

### Movement Management
- `POST /api/v1/movements` - Create a new movement
- `GET /api/v1/movements` - Get all movements
- `GET /api/v1/movements/account/{accountId}` - Get movements by account

### Reports
- `GET /api/v1/reports/account-statement` - Generate account statement report (Excel)


## Benefits of This Architecture

1. **Maintainability**: Clear separation of concerns
2. **Testability**: Easy to mock dependencies
3. **Scalability**: Easy to add new features
4. **Flexibility**: Easy to swap implementations
5. **Readability**: Clear structure and purpose for each component
6. **Containerization**: Easy deployment with Docker
7. **Reactive Programming**: Non-blocking I/O with WebFlux
- SpringDoc OpenAPI (Swagger)
- Apache POI (Excel generation)
- Java 17
- Docker & Docker Compose
- Maven 3.9

## Benefits of This Architecture

1. **Maintainability**: Clear separation of concerns
2. **Testability**: Easy to mock dependencies
3. **Scalability**: Easy to add new features
4. **Flexibility**: Easy to swap implementations
5. **Readability**: Clear structure and purpose for each component
