FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY common ./common
COPY shipping ./shipping
RUN mvn -q -pl shipping -am package -DskipTests

FROM eclipse-temurin:21-jre
COPY --from=build /build/shipping/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
