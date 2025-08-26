# Multi-stage build for Eventpic Spring Boot app

# 1) Build stage: use Maven with Temurin JDK 21
FROM maven:3.9.7-eclipse-temurin-21 AS build
WORKDIR /build

# Copy POM first to leverage layer caching for dependency download
COPY eventpic/pom.xml eventpic/pom.xml

# Pre-fetch dependencies (cache Maven repo)
RUN --mount=type=cache,target=/root/.m2 mvn -f eventpic/pom.xml -q -DskipTests dependency:go-offline

# Copy source and build
COPY eventpic/ eventpic/
RUN --mount=type=cache,target=/root/.m2 mvn -f eventpic/pom.xml -DskipTests package

# 2) Runtime stage: minimal JRE
FROM eclipse-temurin:21-jre
WORKDIR /app

# Optional: JVM options can be passed via JAVA_OPTS
ENV JAVA_OPTS=""

# Copy built jar
COPY --from=build /build/eventpic/target/eventpic-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
