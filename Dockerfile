FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY pom.xml ./
COPY lib lib
COPY src src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -q package -DskipTests -Dcheckstyle.skip -Dspring-javaformat.skip=true \
    && mv target/spring-petclinic-*.jar /app.jar

FROM eclipse-temurin:25.0.5.1_2-jre-alpine
COPY --from=build /app.jar /app.jar
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60.0"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
