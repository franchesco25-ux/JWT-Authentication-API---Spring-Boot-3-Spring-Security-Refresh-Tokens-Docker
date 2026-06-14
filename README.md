# JWT Authentication API

A secure REST API built with Spring Boot and Spring Security implementing JWT-based authentication, Refresh Tokens, validation, and containerized deployment using Docker.

## Features

- User Registration
- User Login Authentication
- JWT Access Token generation
- Refresh Token mechanism
- Token renewal endpoint
- Request validation using Bean Validation
- DTO pattern implementation
- Global exception handling
- Password hashing with BCrypt
- Spring Security integration
- Docker containerization
- Unit and integration testing (in progress)

## Technologies

- Java 21
- Spring Boot 3
- Spring Security 6
- JWT
- JPA / Hibernate
- PostgreSQL / MySQL
- Docker
- Maven
- JUnit 5
- Mockito
- MockMvc

## Endpoints

POST /auth/register

POST /auth/login

POST /auth/refresh-token

## Security Features

- Stateless Authentication
- JWT Access Tokens
- Refresh Token Rotation
- Password Encryption with BCrypt
- Request Validation
- Exception Handling

## Docker

The application can be executed inside a Docker container, providing a consistent environment for development and deployment.

## Future Improvements

- Role Based Access Control (RBAC)
- Email Verification
- Password Reset
- OAuth2 Authentication
- CI/CD Pipeline
