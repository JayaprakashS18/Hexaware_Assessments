# Evidence to capture after running the project

Save genuine screenshots here after executing the commands in README.md:

1. `docker compose up --build -d` – successful image build and startup.
2. `docker compose ps` – database healthy and application running.
3. `docker compose logs --tail=100 application` – Spring Boot startup and datasource connection.
4. `docker compose exec database ... SELECT 1` – successful SQL query.

Do not submit expected output as if it were actual run evidence. The application source project and Docker runtime were not provided during preparation, so these screenshots remain to be collected.
