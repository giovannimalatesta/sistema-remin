# Stage 1: build con Maven Wrapper + JDK 25
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline

COPY src src
RUN ./mvnw -B -DskipTests package

# Stage 2: runtime JRE 25 liviano con usuario no-root
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN useradd -r -u 1001 -m app && mkdir -p /app/uploads /app/data && chown -R app:app /app
COPY --from=build /workspace/target/app.jar /app/app.jar

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:+ExitOnOutOfMemoryError", "-jar", "/app/app.jar"]
