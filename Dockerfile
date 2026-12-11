# Use Java 25 runtime
FROM eclipse-temurin:25-jre

# Set working directory inside the container
WORKDIR /app

# Copy the Spring Boot JAR into the container
COPY target/task-management-0.0.1-SNAPSHOT.jar app.jar

# Application port
EXPOSE 8081

# Start the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
