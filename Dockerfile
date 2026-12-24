# Stage 1: Build the Spring Boot JAR using Maven and JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml first to leverage Docker layer caching
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy source code and build executable JAR
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Run the JAR with a lightweight Java 17 runtime
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# Use in-memory H2 in the container so restarts never hit file lock errors.
# DataInitializer automatically re-seeds the demo accounts and sample events on startup.
ENV SPRING_DATASOURCE_URL="jdbc:h2:mem:college_events_db;DB_CLOSE_DELAY=-1"
ENV SPRING_THYMELEAF_CACHE="true"

EXPOSE 8080

# Sized comfortably for Render's 512 MB free tier
ENTRYPOINT ["sh", "-c", "java -Xms128m -Xmx256m -Dserver.port=${PORT:-8080} -jar app.jar"]
