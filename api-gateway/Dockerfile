FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY api-gateway/pom.xml .
COPY api-gateway/src ./src

RUN mvn dependency:go-offline -B
RUN mvn clean package -DskipTests

FROM library/sapmachine:21 AS runner

WORKDIR /app
COPY --from=builder /app/target/*.jar ./app.jar
EXPOSE 4004
ENTRYPOINT ["java", "-jar", "app.jar"]