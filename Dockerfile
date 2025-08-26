# Stage 1: Build the app with OpenJDK 17 (Jammy)
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src
RUN ./mvnw clean package -DskipTests

# Stage 2: Run the app with OpenJDK 17 JRE (Jammy)
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /app/target/jobconnect-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
