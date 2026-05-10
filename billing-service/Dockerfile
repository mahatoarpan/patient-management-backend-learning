FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY billing-service/pom.xml .
COPY billing-service/src ./src

RUN mkdir -p /protos
COPY protos/billing_service.proto /protos/billing_service.proto

RUN mvn dependency:go-offline -B
RUN mvn clean package -DskipTests

FROM library/sapmachine:21 AS runner

WORKDIR /app
COPY --from=builder /app/target/*.jar ./app.jar
EXPOSE 4001
EXPOSE 9001
ENTRYPOINT ["java", "-jar", "app.jar"]