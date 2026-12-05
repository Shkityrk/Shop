FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY common ./common
COPY auth ./auth
RUN mvn -q -pl auth -am package -DskipTests

FROM eclipse-temurin:21-jre
COPY --from=build /build/auth/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
