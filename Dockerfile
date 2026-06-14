#construccion del jar
#Dockerfile esta dividido en 2 capas
FROM maven:3.8.5-openjdk-17 AS build

WORKDIR /app

COPY pom.xml ./
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

RUN ls -la /app/target

#Construccion de la imagen final
FROM eclipse-temurin:17-alpine

WORKDIR /app

COPY --from=build /app/target/pe-0.0.1-SNAPSHOT.jar /app/pe.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/pe.jar"]