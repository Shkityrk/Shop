FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY common ./common
COPY cart ./cart
RUN mvn -q -pl cart -am package -DskipTests

FROM eclipse-temurin:21-jre
COPY --from=build /build/cart/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
