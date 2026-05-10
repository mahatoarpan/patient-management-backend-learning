FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

COPY analytics-service/pom.xml .
COPY analytics-service/src ./src

RUN mkdir -p /protos
COPY protos/patient_event.proto /protos/patient_event.proto


RUN mvn dependency:go-offline -B
RUN mvn clean package -DskipTests

FROM library/sapmachine:21 AS runner

WORKDIR /app
COPY --from=builder /app/target/*.jar ./app.jar
EXPOSE 4002
ENTRYPOINT ["java", "-jar", "app.jar"]