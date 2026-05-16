# Local MySQL Runbook

## Default Connection

- Host: `localhost`
- Port: `3306`
- Database: `rjlp`
- Username: `root`
- Password: `123456`

## Initialize Database

```bash
mysql -uroot -p123456 < scripts/init-local-mysql.sql
```

After the database exists, start the backend. Flyway will create tables and seed development data automatically.

```bash
cd backend
mvn spring-boot:run
```

## Common Startup Errors

- `Unknown database 'rjlp'`: run `scripts/init-local-mysql.sql`.
- `Port 8080 was already in use`: stop the old backend process or start with another port:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

- `/actuator/health` returns `DOWN`: local Redis is not running. Core APIs can still work; start Redis when you need rate-limit Redis health to be UP.
