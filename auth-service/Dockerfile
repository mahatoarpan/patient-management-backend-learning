FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY auth-service/pom.xml .
COPY auth-service/src ./src

RUN mvn dependency:go-offline -B
RUN mvn clean package -DskipTests

FROM library/sapmachine:21 AS runner

WORKDIR /app
COPY --from=builder /app/target/*.jar ./app.jar
EXPOSE 4005
ENTRYPOINT ["java", "-jar", "app.jar"]