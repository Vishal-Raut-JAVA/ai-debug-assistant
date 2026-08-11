# AI Debug Assistant

A Spring Boot REST API that takes a Java stack trace and returns an AI-generated
root cause explanation and suggested fix, powered by Google's Gemini API.
Every analysis is saved to PostgreSQL so you can search past errors later.

---

## How it works (architecture)

```
Client (Postman / curl)
      |
      v
DebugController   -> validates the request
      |
      v
DebugService       -> orchestrates the flow
      |                      |
      v                      v
GeminiService          ExceptionRecordRepository
(calls Gemini API)     (saves to PostgreSQL)
```

1. You POST a stack trace to `/api/debug/analyze`.
2. `GeminiService` builds a structured prompt and calls Gemini's `generateContent` API.
3. The AI reply is parsed into: exception type, explanation, fix.
4. `DebugService` saves the record to PostgreSQL via `ExceptionRecordRepository`.
5. You get back a clean JSON response.
6. Later, `/api/debug/history` and `/api/debug/history/search` let you browse past results.

---

## Prerequisites

**Option A (recommended if you don't have Java/Maven installed): Docker Desktop only.**
Docker builds Java, Maven, the app, AND Postgres for you — nothing else to install.

**Option B: Java 17+, Maven 3.8+, and PostgreSQL installed locally.**

---

## Running with Docker (Option A — easiest)

### Step 1 — Get a free Gemini API key
Go to https://aistudio.google.com/app/apikey, sign in with Google, click
"Create API key", and copy it.

### Step 2 — Add your key
In the project folder, copy `.env.example` to a new file named `.env`, and paste
your real key in:
```
GEMINI_API_KEY=your_actual_gemini_key_here
```

### Step 3 — Start everything
Open a terminal in the project folder (where `docker-compose.yml` is) and run:
```bash
docker compose up --build
```
This does everything in one command:
- Pulls a Postgres image and starts a database container (`ai-debug-postgres`)
- Builds the Spring Boot app inside a Maven+Java container (no local install needed)
- Starts the app container, connected to Postgres, on **http://localhost:8080**

First run takes a few minutes (downloading images + dependencies). Later runs are much faster.

### Step 4 — Stop it
```bash
docker compose down
```
Your data stays saved (in a Docker volume) even after stopping — use
`docker compose down -v` only if you want to wipe the database too.

Once it's running, skip ahead to the **"Try it"** section below — same curl commands work.

---

## Running locally with Maven (Option B)

### Step 1 — Get a free Gemini API key

1. Go to https://aistudio.google.com/app/apikey
2. Sign in with a Google account.
3. Click "Create API key" and copy it.

## Step 2 — Create the PostgreSQL database

```bash
psql -U postgres -c "CREATE DATABASE ai_debug_assistant;"
```

(Or use pgAdmin / any GUI to create a database named `ai_debug_assistant`.)

## Step 3 — Configure the app

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.username=your_postgres_username
spring.datasource.password=your_postgres_password
```

Set your Gemini key as an environment variable (recommended — keeps it out of git):

```bash
# macOS/Linux
export GEMINI_API_KEY=your_actual_key_here

# Windows PowerShell
$env:GEMINI_API_KEY="your_actual_key_here"
```

(Alternative: just paste the key directly into `application.properties` in place of
`YOUR_GEMINI_API_KEY_HERE` — fine for local demos, just don't push it to GitHub.)

## Step 4 — Run it

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080**. Hibernate auto-creates the
`exception_records` table on first run.

---

## Try it

### Analyze a stack trace

```bash
curl -X POST http://localhost:8080/api/debug/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "stackTrace": "java.lang.NullPointerException: Cannot invoke \"com.example.User.getName()\" because \"user\" is null\n\tat com.example.UserService.printName(UserService.java:15)\n\tat com.example.Main.main(Main.java:8)"
  }'
```

Response:
```json
{
  "id": 1,
  "exceptionType": "java.lang.NullPointerException",
  "explanation": "The 'user' variable was never assigned an object before calling getName() on it...",
  "suggestedFix": "Check that the User object is initialized before use. Add a null check, e.g. if (user != null) { ... }, or use Optional<User>.",
  "analyzedAt": "2026-08-11T10:15:30"
}
```

### View all history

```bash
curl http://localhost:8080/api/debug/history
```

### Get one record by ID

```bash
curl http://localhost:8080/api/debug/history/1
```

### Search by exception type

```bash
curl "http://localhost:8080/api/debug/history/search?keyword=NullPointer"
```

---

## Run the tests

```bash
mvn test
```

---

## Project structure

```
ai-debug-assistant/
├── pom.xml
├── README.md
├── Dockerfile
├── docker-compose.yml
├── .dockerignore
├── .env.example
└── src
    ├── main
    │   ├── java/com/vishal/aidebugassistant/
    │   │   ├── AiDebugAssistantApplication.java   # entry point
    │   │   ├── controller/DebugController.java    # REST endpoints
    │   │   ├── service/
    │   │   │   ├── DebugService.java               # orchestration
    │   │   │   └── GeminiService.java               # Gemini API integration
    │   │   ├── model/ExceptionRecord.java           # JPA entity
    │   │   ├── repository/ExceptionRecordRepository.java
    │   │   ├── dto/
    │   │   │   ├── AnalyzeRequest.java
    │   │   │   └── AnalyzeResponse.java
    │   │   ├── config/RestTemplateConfig.java
    │   │   └── exception/GlobalExceptionHandler.java
    │   └── resources/application.properties
    └── test/java/com/vishal/aidebugassistant/DebugControllerTest.java
```

---

## Possible next steps (good talking points for interviews)

- Add pagination to `/history` (`Pageable` in the repository).
- Cache identical stack traces so repeated errors skip the Gemini call entirely.
- Add Swagger/OpenAPI docs via `springdoc-openapi`.
- Dockerize with a `Dockerfile` + `docker-compose.yml` (app + Postgres).
- Add rate limiting so one user can't exhaust the free Gemini quota.
