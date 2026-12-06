# syntax=docker/dockerfile:1.7

ARG JDK_IMAGE=eclipse-temurin:25-jdk
ARG JRE_IMAGE=eclipse-temurin:25-jre

FROM ${JDK_IMAGE} AS build
WORKDIR /workspace

ARG SERVICE_NAME

COPY . .

RUN test -n "${SERVICE_NAME}" || (echo "SERVICE_NAME build arg is required" >&2 && exit 1)
RUN sed -i 's/\r$//' ./gradlew && chmod +x ./gradlew
RUN --mount=type=cache,target=/root/.gradle ./gradlew ":${SERVICE_NAME}:bootJar" -x test --no-daemon

FROM ${JRE_IMAGE} AS runtime
WORKDIR /app

ARG SERVICE_NAME
ENV JAVA_OPTS=""

COPY --from=build /workspace/apps/backend/${SERVICE_NAME}/build/libs/*.jar /app/service.jar

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/service.jar"]
