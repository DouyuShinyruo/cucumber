# Build stage - Maven
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /build

# Copy pom.xml and download dependencies (cached layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Copy the jar file from build stage
COPY --from=builder /build/target/*.jar app.jar

# Copy default configuration
COPY src/main/resources/profiles/local.yml ./config/local.yml

# Expose application port
EXPOSE 7000

# Set Java options
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dspring.profiles.active=local -Dspring.config.location=/app/config/ -jar /app/app.jar"]
