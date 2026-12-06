FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY common ./common
COPY auth ./auth
COPY product ./product
COPY cart ./cart
COPY warehouse ./warehouse
COPY shipping ./shipping
RUN mvn -q -pl warehouse -am package -DskipTests

FROM eclipse-temurin:21-jre
COPY --from=build /build/warehouse/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
