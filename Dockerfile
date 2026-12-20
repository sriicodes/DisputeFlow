
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 10000

ENV JAVA_OPTS="-XX:MaxRAMPercentage=70.0"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
