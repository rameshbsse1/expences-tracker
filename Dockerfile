# Multi-stage build for the expense tracker (Spring Boot 3.3.5, Java 17).
#
# Build stage: Maven + JDK 17, compiles the app and packages the jar.
# Runtime stage: JRE 17 only, so the final image stays small.
#
# Tuned for Render Free (512 MB RAM, 0.1 CPU):
# - Heap is capped well below 512 MB (-Xmx384m) so the JVM, Metaspace and
#   native memory fit in the container. Override with JAVA_OPTS if needed.
# - Serial GC (-XX:+UseSerialGC) suits a single-CPU, low-memory container.
# - The server port comes from $PORT when Render sets it (see
#   server.port=${PORT:8080} in application.properties).

# ---- Build stage ----
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_OPTS="-Xmx384m -Xms128m -XX:+UseSerialGC"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
