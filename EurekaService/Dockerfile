# syntax=docker/dockerfile:1

# Etapa 1: compilar la aplicación
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY src ./src

# Las pruebas usan Testcontainers y necesitan Docker: se ejecutan fuera, con ./mvnw test.
# La caché de Maven se comparte entre los servicios; "locked" evita que dos la escriban a la vez.
RUN --mount=type=cache,id=electionsgt-m2,target=/root/.m2,sharing=locked \
    sh ./mvnw -B -q clean package -DskipTests

# Etapa 2: ejecutar únicamente la aplicación
FROM bellsoft/liberica-openjdk-alpine:25

WORKDIR /app

COPY --from=build /app/target/*.jar /app/app.jar

EXPOSE 8081

# La opción evita avisos de la JVM en texto plano, fuera de los logs JSON (los causa XStream, de Eureka).
ENTRYPOINT ["java", "--sun-misc-unsafe-memory-access=allow", "-jar", "/app/app.jar"]
