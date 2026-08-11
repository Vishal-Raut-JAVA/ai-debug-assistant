# ---------- Stage 1: Build the app using Maven + Java 17 ----------
# This stage downloads dependencies and compiles the project into a runnable .jar
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Download dependencies first (separate layer = faster rebuilds when only code changes)
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# ---------- Stage 2: Run the app using a small Java runtime ----------
# We don't need Maven or the full JDK to RUN the app, just a JRE -> smaller final image
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
