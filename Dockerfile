FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY pom.xml ./
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -ntp clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /workspace/target/kredi-risk-sistemi-3.0.0.jar /app/riskora.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/riskora.jar"]
