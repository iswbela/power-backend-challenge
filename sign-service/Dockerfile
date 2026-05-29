# ─── Stage 1: Build ───────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Copia os POMs e instala o pai no repositório local
WORKDIR /build
COPY pom.xml ./pom.xml
COPY crm-service/pom.xml ./crm-service/pom.xml
COPY sign-service/pom.xml ./sign-service/pom.xml
RUN mvn -N install -B

# Cache de dependências do módulo
WORKDIR /build/sign-service
RUN mvn dependency:go-offline -B

# Build
COPY sign-service/src ./src
RUN mvn package -DskipTests -B

# ─── Stage 2: Runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser
USER appuser

COPY --from=builder /build/sign-service/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "app.jar"]
