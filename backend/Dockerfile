FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Tải thư viện trước để lần build sau dùng lại cache khi chỉ đổi code
COPY pom.xml lombok.config ./
RUN mvn -q -B dependency:go-offline

COPY src ./src
RUN mvn -q -B clean package -DskipTests -Pprod

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

# Mặc định prod (cổng 8080); docker-compose đổi sang dev (cổng 8888)
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080

ENTRYPOINT ["java","-Xms256m","-Xmx512m","-jar","app.jar"]
