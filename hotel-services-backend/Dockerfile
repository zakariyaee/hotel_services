FROM maven:3.9-eclipse-temurin-21 AS test
WORKDIR /build
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp test

FROM test AS build
RUN mvn -B -ntp -DskipTests package && cp target/*.jar /hotel-services.jar

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S -G app app
WORKDIR /app
COPY --from=build /hotel-services.jar app.jar
USER app
EXPOSE 8090
ENTRYPOINT ["java", "-jar", "app.jar"]
