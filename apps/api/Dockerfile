FROM eclipse-temurin:27.0.1.1_4-jdk AS build
WORKDIR /src
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -B -q -DskipTests package && cp target/*.jar /app.jar

FROM eclipse-temurin:27.0.1.1_4-jre
RUN groupadd --system adopet && useradd --system --gid adopet --no-create-home adopet
WORKDIR /app
COPY --from=build /app.jar app.jar
USER adopet
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
