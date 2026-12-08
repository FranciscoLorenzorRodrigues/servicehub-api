FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* && useradd --system --uid 10001 servicehub
COPY --from=build /workspace/target/servicehub-api-0.0.1-SNAPSHOT.jar app.jar
USER servicehub
EXPOSE 8090
ENTRYPOINT ["java","-jar","/app/app.jar"]
