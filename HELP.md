# Building and Running the Application with Docker Compose

This guide explains how to build and run the application using Docker Compose.

## Prerequisites

- Docker and Docker Compose installed on your system
- Java 21 or later (for local development)
- Maven (for local development)

## Building and Starting the Application

1. First, build the Spring Boot application JAR:
   ```bash
   ./mvnw clean package -DskipTests
   ```

2. Build and start all services using Docker Compose:
   ```bash
   docker-compose up -d --build
   ```

   This command will:
   - Build the Spring Boot application image
   - Pull required images (MySQL, Redis, RocketMQ)
   - Create and start all containers in detached mode
