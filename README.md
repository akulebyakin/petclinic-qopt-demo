# PetClinic with Query Optimizer

[Spring PetClinic](https://github.com/spring-projects/spring-petclinic) connected to
[Query Optimizer](https://github.com/akulebyakin/bsc-diploma-query-optimizer), with a filled database. One command starts everything.

> **Тестируете Query Optimizer? Начните с [инструкции для тестировщика](https://github.com/akulebyakin/bsc-diploma-query-optimizer/blob/main/docs/ux/usability/tester-guide.md)**: шаги со скриншотами.
> Задания в [форме](https://docs.google.com/forms/d/e/1FAIpQLSdZfHZ5pdsLtkMYSIiubn1yLA6Yi_H6gjFH5zGmB6OpHqPY_A/viewform).

## Start

You need [Docker](https://docs.docker.com/get-started/get-docker/) with at least 6 GB of memory and 10 GB of free disk space.

```bash
git clone https://github.com/akulebyakin/petclinic-qopt-demo.git
cd petclinic-qopt-demo
docker compose up -d
docker compose logs -f setup
```

Clone into your home folder. The first start takes 5 to 15 minutes: wait for `Ready` in the log.

| Open | Address |
|---|---|
| Query Optimizer | <http://localhost:8088> |
| PetClinic | <http://localhost:8080> |

| Sign in to Query Optimizer | |
|---|---|
| Email | `tester@example.org` |
| Password | `petclinic-demo` |

The project `petclinic` is already connected. Pages that you open in PetClinic appear in Query Optimizer after the next analysis.

## Stop

| | Command |
|---|---|
| Stop, keep the data | `docker compose stop` |
| Continue, and load the pages again | `docker compose up -d` |
| Delete everything | `docker compose down -v` |

## If something is wrong

| Problem | What to do |
|---|---|
| "port is already allocated" | Choose another port: `PETCLINIC_PORT=9080 QOPT_PORT=9088 KEYCLOAK_PORT=9180 PETCLINIC_DB_PORT=5434 docker compose up -d` |
| A service stops or restarts | Give Docker more memory: Docker Desktop, Settings, Resources |
| The problem list is empty after a day | Run `docker compose up -d` again |

Accounts and passwords here are for this demo only. All ports are open on your computer only.

More about PetClinic itself: [docs/petclinic.md](docs/petclinic.md).
