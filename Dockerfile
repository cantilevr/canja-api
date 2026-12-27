FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
RUN ./gradlew --no-daemon --quiet dependencies > /dev/null
COPY mcp-tools.json ./
COPY src/main src/main
RUN ./gradlew --no-daemon --quiet bootJar

FROM eclipse-temurin:25-jre
RUN useradd --system --uid 10001 --no-create-home canja
WORKDIR /app
COPY --from=build /src/build/libs/canja-api.jar canja-api.jar
USER 10001
ARG REVISION
ENV SENTRY_RELEASE=$REVISION \
    LOGGING_STRUCTURED_FORMAT_CONSOLE=logstash
EXPOSE 8080 8081
ENTRYPOINT ["java", "-jar", "/app/canja-api.jar"]
