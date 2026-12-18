# ⚡ Rate Limiter

<p align="center">
  <strong>A thread-safe, in-memory rate limiter built from scratch using Core Java.</strong>
  <br/>
  Protect APIs from excessive requests using configurable rate-limiting algorithms.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Maven-Build-blue?logo=apachemaven" alt="Maven"/>
  <img src="https://img.shields.io/badge/JUnit-5-green?logo=junit5" alt="JUnit 5"/>
  <img src="https://img.shields.io/badge/Concurrency-Thread--Safe-purple" alt="Thread safe"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow" alt="MIT License"/>
</p>

---

## 🚀 Overview

Rate Limiter is a lightweight Java library that controls how frequently clients can access specific resources.

It maintains independent rate-limit states for each **client and endpoint combination**, ensuring that one client's activity does not affect another.

The project is built using Core Java without relying on Spring Boot or external rate-limiting libraries.

### ✨ Key Features

- **Multiple Algorithms:** Sliding Window and Token Bucket.
- **Configurable Policies:** Choose the rate-limiting strategy through configuration.
- **Thread Safety:** Safely handles concurrent requests.
- **Client Isolation:** Maintains independent state for every `(clientId, endpoint)` pair.
- **Automatic Cleanup:** Removes inactive client states using a scheduled cleanup service.
- **Statistics:** Tracks total allowed and rejected requests.
- **Lightweight:** Uses in-memory data structures without an external database.

---

## ⚙️ Rate-Limiting Algorithms

### 1. Sliding Window

Controls the number of requests allowed within a specified time window.

**Example configuration:**

- Request limit: 5
- Time window: 60 seconds

A client can make up to 5 requests within the rolling 60-second window. Once the limit is reached, additional requests are rejected until an earlier request expires from the window.

### 2. Token Bucket

Controls request flow using a bucket of tokens.

**Example configuration:**

- Bucket capacity: 10 tokens
- Refill rate: 2 tokens per second

Each accepted request consumes one token. Tokens are continuously replenished at the configured rate, up to the bucket capacity.

When the bucket is empty, requests are rejected until another token becomes available.

---

## 🏗️ Architecture

```text
                    Incoming Request
                           |
                           v
                       RateLimiter
                           |
                           v
                 ClientResourceKey
                  (clientId, endpoint)
                           |
                           v
                    ClientState
                           |
                           v
                  RateLimitAlgorithm
                     /         \
                    /           \
                   v             v
            Sliding Window   Token Bucket
                   \             /
                    \           /
                     v         v
                   RateLimitResult
                           |
                           v
                  Allowed / Rejected
```

### Project Structure

```text
RateLimiter/
│
├── src/
│   ├── main/
│   │   └── java/com/ratelimiter/
│   │       ├── algorithm/
│   │       │   ├── RateLimitAlgorithm.java
│   │       │   ├── SlidingWindowAlgorithm.java
│   │       │   └── TokenBucketAlgorithm.java
│   │       │
│   │       ├── ClientResourceKey.java
│   │       ├── ClientState.java
│   │       ├── RateLimitConfig.java
│   │       ├── RateLimitResult.java
│   │       ├── RateLimiter.java
│   │       ├── StateCleanupService.java
│   │       └── Stats.java
│   │
│   └── test/
│       └── java/com/ratelimiter/
│
├── pom.xml
└── README.md
```

---

## 💻 Getting Started

### Prerequisites

- Java 21 or later
- Apache Maven 3.9 or later
- Git

### Clone the repository

```bash
git clone https://github.com/Raunak361/Rate-Limiter.git
cd Rate-Limiter
```

### Build the project

```bash
mvn clean install
```

### Run tests

```bash
mvn test
```

### Generate test coverage report

```bash
mvn clean test
```

Open the generated JaCoCo report:

```text
target/site/jacoco/index.html
```

---

## 🔧 Usage

Create a rate limiter and configure a policy:

```java
RateLimiter limiter = new RateLimiter();

RateLimitConfig config = new RateLimitConfig(
        RateLimitConfig.Policy.SLIDING_WINDOW,
        5,
        60000,
        0,
        0
);

try {
    RateLimitResult result = limiter.check(
            "client-A",
            "/api/chat",
            config
    );

    if (result.allowed()) {
        System.out.println("Request allowed");
    } else {
        System.out.println("Request rejected");
    }

    System.out.println("Remaining: " + result.remaining());
    System.out.println("Reset after: " + result.resetAfterMs() + " ms");

} finally {
    limiter.shutdown();
}
```

### RateLimitResult

Each request returns:

| Field | Description |
|---|---|
| `allowed` | Whether the request is accepted |
| `remaining` | Remaining immediate capacity |
| `resetAfterMs` | Time until capacity becomes available |

---

## 🧵 Concurrency

The rate limiter is designed to handle multiple threads accessing the same client-resource state.

Thread safety is maintained using Java synchronization and concurrent data structures.

The concurrency test simulates 100 concurrent requests against a limit of 10 requests.

Expected result:

```text
Allowed: 10
Rejected: 90
```

---

## 🧹 Automatic State Cleanup

Maintaining state for every client-resource combination indefinitely can lead to unnecessary memory consumption.

The `StateCleanupService` periodically checks client states and removes those that have been inactive beyond the configured timeout.

This helps prevent inactive entries from accumulating indefinitely.

---

## 📊 Monitoring

The `Stats` component tracks:

- Total allowed requests
- Total rejected requests
- Active client-resource keys

These statistics provide a basic view of rate-limiter activity.

---

## 🧪 Testing

The project uses **JUnit 5** for automated testing and **JaCoCo** for code coverage analysis.

Testing includes:

- Configuration validation
- Sliding Window behavior
- Token Bucket behavior
- Request acceptance and rejection
- Independent client and endpoint states
- Concurrent request handling
- Inactive state cleanup

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core implementation |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| JaCoCo | Code coverage |
| Java Concurrency API | Thread safety and scheduling |

---

## 🔮 Future Improvements

- Redis-backed distributed rate limiting
- Spring Boot integration
- REST API gateway integration
- Configurable rate-limit policies per endpoint
- Performance benchmarking
- Improved deterministic time-based testing

---

## 👨‍💻 Author

**Raunak**

GitHub: [@Raunak361](https://github.com/Raunak361)

---

<p align="center">
  <strong>Built to understand rate limiting, concurrency, and backend system design from the ground up. ⚡</strong>
</p>