# Assigment-101

This project is a Spring Boot application that uses PostgreSQL for persistent data and Redis for virality score, guardrails, and notification flow.

## Prerequisites

- Java 17
- Docker
- PowerShell

## 1. Clone the project

```powershell
git clone https://github.com/Ayaz-Deraiya/Assignment101.git
cd Assigment-101
```

## 2. Start PostgreSQL and Redis with Docker

Run PostgreSQL on port `5431` and Redis on port `6379`.

```powershell
docker run --name assignment101-postgres `
  -e POSTGRES_USER=postgres `
  -e POSTGRES_PASSWORD=your_password`
  -e POSTGRES_DB=postgres `
  -p 5431:5432 `
  -d postgres:latest
```

```powershell
docker run --name assignment101-redis `
  -p 6379:6379 `
  -d redis:7 `
  redis-server --requirepass your_password
```

## 3. Create `.env` in the root directory

Create a file named `.env` in the project root and add:

```env
DB_URL=jdbc:postgresql://localhost:5431/postgres
DB_USERNAME=postgres
DB_PASSWORD=your_password

REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_password

SERVER_PORT=8080
```

## 4. Build the jar

From the root directory, run:

```powershell
.\mvnw.cmd clean package -DskipTests
```

After the build finishes, the jar will be available at `target\Assigment-101-0.0.1-SNAPSHOT.jar`.

## 5. Run the jar

```powershell
java -jar target\Assigment-101-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`.

## 6. Test the endpoints

Open another PowerShell window and run the requests below.

### Create a post

```powershell
$post = Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/posts" `
  -ContentType "application/json" `
  -Body '{"authorId":1,"content":"This is my first post"}'

$post
```

### Add a comment to that post

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/posts/$($post.id)/comments" `
  -ContentType "application/json" `
  -Body '{"authorId":2,"content":"Nice post","depthLevel":1}'
```

### Like the post

```powershell
Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/posts/$($post.id)/like" `
  -ContentType "application/json" `
  -Body '{"userId":3}'
```

If all three requests return a success response, the project is running correctly.
