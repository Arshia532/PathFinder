# Build stage: compile the Spring Boot app into a runnable jar with JDK 26.
FROM eclipse-temurin:26-jdk AS build
WORKDIR /app
# The Maven wrapper needs unzip to use the .zip whose checksum is in maven-wrapper.properties.
RUN apt-get update && apt-get install -y --no-install-recommends unzip && rm -rf /var/lib/apt/lists/*
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sh ./mvnw -B dependency:go-offline
COPY src src
RUN sh ./mvnw -B package -DskipTests

# Run stage: only the JRE and the jar, so the image stays small.
FROM eclipse-temurin:26-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
