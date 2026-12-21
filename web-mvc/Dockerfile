FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# pom.xml để Java 22, ở đây build bằng Java 21 (bản LTS, giống backend)
COPY src ./src
RUN mvn -q -B clean package spring-boot:repackage -DskipTests \
    -Dmaven.compiler.source=21 -Dmaven.compiler.target=21

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar
EXPOSE 8081

ENTRYPOINT ["java","-Xms128m","-Xmx256m","-jar","app.jar"]
