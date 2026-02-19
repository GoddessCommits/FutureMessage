# backend

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/backend-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Related Guides

- Scheduler ([guide](https://quarkus.io/guides/scheduler)): Schedule jobs and tasks
- Hibernate ORM ([guide](https://quarkus.io/guides/hibernate-orm)): Define your persistent model with Hibernate ORM and Jakarta Persistence
- Hibernate Validator ([guide](https://quarkus.io/guides/validation)): Validate object properties (field, getter) and method parameters for your beans (REST, CDI, Jakarta Persistence)
- REST ([guide](https://quarkus.io/guides/rest)): A Jakarta REST implementation utilizing build time processing and Vert.x. This extension is not compatible with the quarkus-resteasy extension, or any of the extensions that depend on it.
- JDBC Driver - PostgreSQL ([guide](https://quarkus.io/guides/datasource)): Connect to the PostgreSQL database via JDBC

## Provided Code

### Hibernate ORM

Create your first JPA entity

[Related guide section...](https://quarkus.io/guides/hibernate-orm)



### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)

## Production-like Email Testing

This project sends scheduled emails through SendGrid from the scheduler in
`/Users/roby/Desktop/future-apps/messageFutureBE/backend/src/main/java/com/yourcompany/message/service/ScheduledMessageService.java`.

### 1. Prerequisites

Set these environment variables in `/Users/roby/Desktop/future-apps/messageFutureBE/backend/.env`:

- `SENDGRID_API_KEY`
- `SENDGRID_SENDER_EMAIL`
- `ENCRYPTION_KEY` (must be 16/24/32 bytes for AES)

### 2. Start the stack

```shell
cd /Users/roby/Desktop/future-apps/messageFutureBE/backend
docker compose up -d --build
```

### 3. Verify HTTPS routing

```shell
curl -vk https://localhost/messages
```

Expected result:
- TLS handshake succeeds.
- API responds (status code may vary based on auth and current data).

### 4. Create a scheduled message

Use a JWT valid for your environment:

```shell
curl -k -X POST https://localhost/messages \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT>" \
  -d '{
    "emailRecipient":"<recipient@example.com>",
    "subject":"Production-like test",
    "content":"Email delivery validation",
    "sendAt":"2026-02-19T23:59:00Z"
  }'
```

Expected result:
- HTTP `201 Created`
- record persisted with `PENDING` status.

### 5. Trigger delivery immediately

```shell
curl -k -X POST https://localhost/messages/process \
  -H "Authorization: Bearer <JWT>"
```

Expected result:
- HTTP `202 Accepted`
- scheduled message transitions to `SENT` or `FAILED`.

### 6. Validate status and logs

```shell
curl -k "https://localhost/messages?status=SENT" -H "Authorization: Bearer <JWT>"
curl -k "https://localhost/messages?status=FAILED" -H "Authorization: Bearer <JWT>"
docker compose logs -f backend
```

Expected result:
- successful sends appear as `SENT`.
- failures appear as `FAILED` and include error details in backend logs.

### 7. Failure-path checks (required for production readiness)

Run these one at a time and verify behavior:
- invalid `SENDGRID_API_KEY` -> message becomes `FAILED`.
- invalid recipient address -> message becomes `FAILED`.
- duplicate manual processing -> already `SENT` messages are not resent.

### 8. CORS check for frontend integration

If frontend is a different origin, validate preflight:

```shell
curl -k -i -X OPTIONS 'https://localhost/messages' \
  -H 'Origin: https://<frontend-host>' \
  -H 'Access-Control-Request-Method: POST' \
  -H 'Access-Control-Request-Headers: content-type,authorization'
```

Expected result:
- `access-control-allow-origin` includes frontend origin.
- allowed methods/headers match frontend request.
