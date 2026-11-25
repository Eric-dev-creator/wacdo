FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system wacdo && useradd --system --gid wacdo wacdo
COPY --from=build --chown=wacdo:wacdo /build/target/demo-0.0.1-SNAPSHOT.jar app.jar
USER wacdo
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
