FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

COPY common /app/common
COPY server /app/server

RUN mvn -f common/pom.xml install -DskipTests

RUN mvn -f server/pom.xml package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/server/target/server-1.0-SNAPSHOT.jar app.jar

EXPOSE 6789/udp
ENTRYPOINT ["java", "-jar", "app.jar"]
