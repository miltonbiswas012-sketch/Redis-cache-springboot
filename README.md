# Spring Boot Redis Cache Demo

This is a runnable Spring Boot project that demonstrates production-style Redis caching with:

- Spring Cache annotations
- Redis as the cache provider
- Lettuce connection pooling
- JSON cache serialization
- Per-cache TTL configuration
- Cache key prefixing
- Fail-open cache error handling
- H2 in-memory database for local testing

## Requirements

- Java 17
- Maven
- Docker Desktop, for local Redis

## Start Redis

From this project folder:

```bash
docker compose up -d
```

Or run Redis directly:

```bash
docker run --name springboot-redis-cache-demo -p 6379:6379 -d redis:7.4-alpine
```

## Run the App

```bash
mvn spring-boot:run
```

The app starts on:

```text
http://localhost:8080
```

If port `8080` is already in use, run it on another port:

```bash
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
```

## Test the Cache

First request:

```bash
curl http://localhost:8080/api/users/1
```

The response comes from the H2 database and is cached in Redis.

Second request:

```bash
curl http://localhost:8080/api/users/1
```

The response comes from Redis. The database method is skipped.

Check how many times the database method has been called:

```bash
curl http://localhost:8080/api/users/cache-stats
```

Clear the user cache:

```bash
curl -X DELETE http://localhost:8080/api/users/cache
```

Update a user and refresh the cache:

```bash
curl -X PUT http://localhost:8080/api/users/1 ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Asha Rao\",\"email\":\"asha.rao@example.com\",\"plan\":\"ENTERPRISE\"}"
```

On macOS/Linux, use:

```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Asha Rao","email":"asha.rao@example.com","plan":"ENTERPRISE"}'
```

## Useful Redis Commands

Open Redis CLI:

```bash
docker exec -it springboot-redis-cache-demo redis-cli
```

List keys:

```bash
KEYS springboot-redis-cache-demo:*
```

Read TTL:

```bash
TTL springboot-redis-cache-demo:users::1
```

Delete one key:

```bash
DEL springboot-redis-cache-demo:users::1
```

## Health Check

```bash
curl http://localhost:8080/actuator/health
```

## How to Test Locally Step by Step

Open PowerShell in the project folder:

```powershell
cd C:\Users\bshov\OneDrive\redis-cache\springboot-redis-cache-demo
```

Start Redis:

```powershell
docker compose up -d
```

Confirm Redis is running:

```powershell
docker ps --filter "name=springboot-redis-cache-demo"
```

Run the Spring Boot application:

```powershell
mvn spring-boot:run
```

If port `8080` is already in use, run on port `18080`:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=18080"
```

Use the same port in all test commands below. The examples use `18080`.

Check application health:

```powershell
curl http://localhost:18080/actuator/health
```

Expected result:

```json
{"status":"UP"}
```

Check initial database read count:

```powershell
curl http://localhost:18080/api/users/cache-stats
```

Expected result before fetching users:

```json
{"databaseReadCount":0}
```

Call the user API for the first time:

```powershell
curl http://localhost:18080/api/users/1
```

Expected result:

```json
{"id":1,"name":"Asha","email":"asha@example.com","plan":"PREMIUM"}
```

Check database read count again:

```powershell
curl http://localhost:18080/api/users/cache-stats
```

Expected result:

```json
{"databaseReadCount":1}
```

Call the same user API again:

```powershell
curl http://localhost:18080/api/users/1
```

Check database read count one more time:

```powershell
curl http://localhost:18080/api/users/cache-stats
```

Expected result should still be:

```json
{"databaseReadCount":1}
```

That proves the second request came from Redis cache instead of the database.

Confirm the Redis key exists:

```powershell
docker exec springboot-redis-cache-demo redis-cli KEYS "springboot-redis-cache-demo:*"
```

Expected result includes:

```text
springboot-redis-cache-demo:users::1
```

Check the cache TTL:

```powershell
docker exec springboot-redis-cache-demo redis-cli TTL "springboot-redis-cache-demo:users::1"
```

The result should be a positive number of seconds remaining.

Clear the cache:

```powershell
curl -X DELETE http://localhost:18080/api/users/cache
```

Confirm the Redis key is removed:

```powershell
docker exec springboot-redis-cache-demo redis-cli KEYS "springboot-redis-cache-demo:*"
```

Call the user API again:

```powershell
curl http://localhost:18080/api/users/1
```

Now the database read count should increase because the cache was cleared:

```powershell
curl http://localhost:18080/api/users/cache-stats
```

Update the user and refresh the cache:

```powershell
curl -X PUT http://localhost:18080/api/users/1 `
  -H "Content-Type: application/json" `
  -d "{\"name\":\"Asha Rao\",\"email\":\"asha.rao@example.com\",\"plan\":\"ENTERPRISE\"}"
```

Fetch the user again:

```powershell
curl http://localhost:18080/api/users/1
```

Expected result:

```json
{"id":1,"name":"Asha Rao","email":"asha.rao@example.com","plan":"ENTERPRISE"}
```

Stop the Spring Boot app with `Ctrl + C`.

Stop Redis when finished:

```powershell
docker compose down
```
