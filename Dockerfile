# Stage 1: Build Frontend
FROM node:20 AS frontend-build
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm install
COPY frontend/ .
RUN npm run build

# Stage 2: Build Backend with Frontend
FROM maven:3.9.4-eclipse-temurin-21 AS backend-build
WORKDIR /app/backend

# First, copy backend pom.xml and download dependencies
COPY backend/pom.xml .
RUN mvn dependency:go-offline -B

# Copy backend source code
COPY backend/src ./src

COPY --from=frontend-build /app/frontend/dist/totp/browser ./src/main/resources/static

# Now build the JAR (includes frontend files)
RUN mvn clean package -DskipTests

# Stage 3: Final Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Copy the built JAR from previous stage
COPY --from=backend-build /app/backend/target/*.jar app.jar

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "app.jar"]
