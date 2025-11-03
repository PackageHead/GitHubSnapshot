# ⚙️ GitHub Org Snapshot Backend (Spring Boot & WebFlux)

This is a backend service built with Spring Boot that acts as a secure proxy for the public GitHub API. It retrieves information about a GitHub organization's repositories, sorts them by stars or update date, and limits the result set before sending it to the frontend.

## 📚 Tech Stack & Dependencies

- **Language:** Java 17+
- **Framework:** Spring Boot 3.2.5+
- **Reactive HTTP Client:** Spring WebFlux (WebClient)
  - Used for non-blocking communication with the external GitHub API
- **Validation:** Spring Boot Starter Validation
  - `@Min`, `@Max` in Controller
- **Build Tool:** Gradle (Primary) and Maven (Alternative pom.xml)
- **Utility:** Lombok (for DTOs and models)

## 🚀 Running the Application

### Using Docker Compose

The simplest way to get the backend running is via the pre-configured Docker Compose file.

#### Prerequisites
- Docker and Docker Compose installed
- The Dockerfile and docker-compose.yml are correctly set up

#### Steps
1. Navigate to the project backend root directory (`./backend`)
2. Build the image and start the container:
   ```bash
   docker compose up --build -d
   ```

The application will be accessible at: http://localhost:8080

> Note: The Docker Compose configuration includes a health check to confirm the service is ready.

### Running Locally (Development)

1. Ensure you have Java 17 or higher installed
2. Navigate to the `./backend/` directory
3. Run the application using the Gradle wrapper:
   ```bash
   ./gradlew bootRun
   ```
   