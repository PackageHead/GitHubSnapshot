FROM eclipse-temurin:17-jdk-focal as builder

WORKDIR /app

COPY build.gradle ./ 
COPY src/ ./src/

COPY gradlew .
RUN chmod +x gradlew

COPY gradle/ ./gradle/

RUN ./gradlew dependencies

RUN ./gradlew bootJar


FROM eclipse-temurin:17-jre-focal

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
