# Small images of compose.server.yml. Context: the root of the repository.
FROM flyway/flyway:12-alpine AS migrate
COPY demo/migrations /flyway/sql

FROM python:3.13-alpine AS visitors
COPY demo/server/visitors.py /visitors.py
USER 65534:65534
CMD ["python", "-u", "/visitors.py"]
