# Query Optimizer images are published for amd64 only. Their contents (Java classes, static files) run on any
# processor, so they are copied here onto a base image of this computer's own processor.
ARG QOPT_VERSION
ARG MODULE=qopt-api
FROM --platform=linux/amd64 ghcr.io/akulebyakin/${MODULE}:${QOPT_VERSION} AS published

FROM eclipse-temurin:25.0.5.1_2-jre-alpine AS java
WORKDIR /app
COPY --from=published /app/ ./
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50.0 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

FROM nginx:1.30.8-alpine-slim AS web
COPY --from=published /etc/nginx/conf.d/default.conf /etc/nginx/conf.d/default.conf
COPY --from=published /etc/nginx/snippets/ /etc/nginx/snippets/
COPY --from=published /etc/nginx/templates/ /etc/nginx/templates/
COPY --from=published /usr/share/nginx/html/ /usr/share/nginx/html/
