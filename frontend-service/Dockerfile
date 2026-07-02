FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -pl frontend-service -am clean package -DskipTests
RUN mkdir -p /out && \
    find /app/frontend-service/target -maxdepth 1 -type f -name "*.jar" ! -name "original-*.jar" -exec cp {} /out/app.jar \;

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=build /out/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]