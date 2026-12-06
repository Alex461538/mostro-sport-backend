FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml ./
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /app/target/ms_security-0.0.1-SNAPSHOT.jar ./app.jar

ENV SERVER_PORT=8000
EXPOSE 8000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
