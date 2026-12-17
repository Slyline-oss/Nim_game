# syntax=docker/dockerfile:1

# ---- Build stage: compile the app and the Vaadin frontend bundle ----
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# Download Maven dependencies first so they are cached between builds
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

# Build the executable JAR in production mode (Vaadin installs Node.js itself)
COPY . .
RUN ./mvnw -B -Pproduction -DskipTests package

# ---- Runtime stage: only a JRE and the JAR ----
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --create-home nims
COPY --from=build /app/target/*.jar app.jar
USER nims

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
