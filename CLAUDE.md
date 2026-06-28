# java-spring-advice-retry

## Objective

Demo project exploring Spring AOP advice patterns — `@Retryable`, custom AOP aspects, `@RestControllerAdvice`, and enterprise patterns like audit logging via `ThreadLocal`.

## Package Structure

```
annotation/       custom marker annotations (@Audit, @Log, @TrackTime, @LimitResponse)
aspect/           AOP aspect classes (AuditAspect, LogAspect, TrackTimeAspect)
advice/           @RestControllerAdvice classes (GlobalExceptionHandler, PostResponseAdvice)
filter/           servlet filters (LoginIdFilter, RequestContext ThreadLocal)
client/           HTTP interface client (PostClient via @HttpExchange)
service/          business logic (PostService with @Retryable)
controller/       REST controllers (PostController)
config/           Spring config (AppConfig)
model/            Post record
```

## Key Concepts

| Concept | How it appears here |
|---|---|
| `@Retryable` | `PostService.getAll()` — retries on `RestClientException`, max 3 attempts |
| `@Backoff` | `delay=1000ms`, `multiplier=2` → waits 1s, then 2s between attempts |
| `@EnableRetry` | Activates Spring's `RetryOperationsInterceptor` (AOP advice) |
| `@Log` + `LogAspect` | `@Around` — logs entry/exit/error on `PostService.getAll()` |
| `@TrackTime` + `TrackTimeAspect` | `@Around` — measures execution time on `PostService.getAll()` |
| `@Audit` + `AuditAspect` | `@AfterReturning` — logs loginId + timestamp after successful call |
| `@LimitResponse` + `PostResponseAdvice` | `ResponseBodyAdvice` — trims response to first 2 posts |
| `GlobalExceptionHandler` | `@ExceptionHandler(Exception.class)` — returns structured 500 JSON |
| `LoginIdFilter` | Reads `x-login-id` header → stores in `ThreadLocal` → cleared in `finally` |

## Advice Layer Guide

| Advice type | Typical layer | Why |
|---|---|---|
| `@ExceptionHandler` | Controller | Shapes HTTP error responses |
| `ResponseBodyAdvice` | Controller | Rewrites HTTP response body |
| `@Audit` (`@AfterReturning`) | Controller | Logs who called which endpoint |
| `@Log` (`@Around`) | Service | Logs business logic entry/exit |
| `@TrackTime` (`@Around`) | Service | Measures business operation duration |
| `@Retryable` | Service | Retry is a business/integration concern |
| `@Cacheable` | Service | Cache is a business/performance concern |

## How Retry Works (Proxy Flow)

```
Controller → PostService proxy (CGLIB) → RetryOperationsInterceptor (AOP advice)
                                              ↓
                                   attempt 1: call PostClient → fail
                                   wait 1000ms
                                   attempt 2: call PostClient → fail
                                   wait 2000ms
                                   attempt 3: call PostClient → success
                                              (or exception propagates → GlobalExceptionHandler → 500)
```

## @Cacheable + @Retryable Ordering

`@Cacheable` wraps `@Retryable` (higher precedence by default):

```
cache HIT  → return immediately, retry never fires
cache MISS → @Retryable fires → on success, result stored in cache
```

## Audit Flow (Enterprise Pattern)

```
Request arrives with x-login-id header
  → LoginIdFilter stores it in ThreadLocal
  → PostClient.getAll() executes
  → AuditAspect (@AfterReturning) reads ThreadLocal → logs loginId + timestamp
  → LoginIdFilter finally block clears ThreadLocal (prevents thread pool leaks)
```

Test with:
```bash
curl -H "x-login-id: mengzhou" localhost:8080/posts
# Logs: [AUDIT] method=PostClient.getAll() loginId=mengzhou timestamp=...
```

## Stack

- Java 21
- Spring Boot 3.3.x
- spring-boot-starter-web
- spring-retry
- spring-boot-starter-aop
- Lombok

## Endpoints

```bash
GET http://localhost:8080/posts    # fetch posts (retried on failure, limited to 2, audited)
```

## Notes

- `@Recover` was removed — failures propagate as 500 via `GlobalExceptionHandler`
- Self-invocation gotcha: `@Retryable`, `@Cacheable`, and custom AOP only fire through the Spring proxy — calling the method from within the same bean bypasses all advice
- `ThreadLocal` must always be cleared in a `finally` block — thread pool reuse causes leaks otherwise
- Stop the app with `kill $(lsof -ti :8080)` to avoid port stuck in TIME_WAIT
