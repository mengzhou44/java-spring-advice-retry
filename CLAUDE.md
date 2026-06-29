# java-spring-advice-retry

## Objective

Demo project exploring Spring AOP advice patterns — `@Retryable`, custom AOP aspects, `@RestControllerAdvice`, and enterprise patterns like audit logging via `ThreadLocal`.

## Package Structure

```
annotation/       custom marker annotations (@Audit, @Log, @TrackTime, @PostMethodIntercept, @PostMethodIntercepts)
aspect/           AOP aspect classes (AuditAspect, LogAspect, TrackTimeAspect, PostMethodInterceptAspect)
advice/           @RestControllerAdvice classes (GlobalExceptionHandler)
handler/          MethodInterceptHandler interface + implementations (LimitPostsHandler)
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
| `@PostMethodIntercept` + `PostMethodInterceptAspect` | `@Around` — generic delegate pattern: looks up a named bean and calls `MethodInterceptHandler.handle()` |
| `LimitPostsHandler` | `MethodInterceptHandler` impl — trims response list to N items (N passed via `value`) |
| `GlobalExceptionHandler` | `@ExceptionHandler(Exception.class)` — returns structured 500 JSON |
| `LoginIdFilter` | Reads `x-login-id` header → stores in `ThreadLocal` → cleared in `finally` |

## Where Each Pattern Lives

**Custom (defined in this project):**

| Pattern | Mechanism | Layer | Why |
|---|---|---|---|
| `@ExceptionHandler` | Spring MVC advice | Controller | Shapes HTTP error responses |
| `@Audit` | Spring AOP (`@AfterReturning`) | Controller | Logs who called which endpoint |
| `@PostMethodIntercept` | Spring AOP (`@Around`) | Any | Generic delegate — layer depends on the handler's concern |
| `@Log` | Spring AOP (`@Around`) | Service | Logs business logic entry/exit |
| `@TrackTime` | Spring AOP (`@Around`) | Service | Measures business operation duration |

**Built-in Spring:**

| Pattern | Mechanism | Layer | Why |
|---|---|---|---|
| `@Retryable` | Spring AOP (Spring Retry) | Service | Retry is a business/integration concern |
| `@Cacheable` | Spring AOP (Spring Cache) | Service | Cache is a business/performance concern |

## Spring AOP Proxy Scope

Spring AOP works on **any Spring-managed bean** — controller, service, component, or a bean created manually via `@Bean` in `@Configuration` (including `PostClient` created by `HttpServiceProxyFactory`). Spring's auto-proxy creator wraps the bean with an AOP proxy after it is registered in the context.

This means AOP annotations (`@Log`, `@PostMethodIntercept`, etc.) can be placed at **any layer**, not just the service layer. The only hard constraint is self-invocation: a method calling another method on the same bean bypasses the proxy, so advice never fires.

## @PostMethodIntercept — Generic Handler Pattern

Replaces hardwired advice with a delegate bean looked up by name at runtime:

```java
// annotation
@PostMethodIntercept(handlerBean = "limitPostsHandler", value = {"3"})
List<Post> getAll();

// handler bean
@Component
public class LimitPostsHandler implements MethodInterceptHandler {
    public Object handle(String[] attributes, JoinPoint jp, Object result) { ... }
}
```

`@PostMethodIntercept` is `@Repeatable` — multiple handlers can be stacked on one method. Java wraps two or more into the `@PostMethodIntercepts` container at runtime, which is why `PostMethodInterceptAspect` has two `@Around` methods (one for each case).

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
  → PostController.getAll() executes
  → AuditAspect (@AfterReturning) reads ThreadLocal → logs loginId + timestamp
  → LoginIdFilter finally block clears ThreadLocal (prevents thread pool leaks)
```

Test with:
```bash
curl -H "x-login-id: mengzhou" localhost:8080/posts
# Logs: [AUDIT] method=PostController.getAll() loginId=mengzhou timestamp=...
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
GET http://localhost:8080/posts    # fetch posts (retried on failure, limited to 3, audited)
```

## Notes

- `@Recover` was removed — failures propagate as 500 via `GlobalExceptionHandler`
- Self-invocation gotcha: `@Retryable`, `@Cacheable`, and custom AOP only fire through the Spring proxy — calling the method from within the same bean bypasses all advice
- Spring AOP works on `PostClient` even though it is created by `HttpServiceProxyFactory` — Spring wraps it with a second AOP proxy after registration
- `ThreadLocal` must always be cleared in a `finally` block — thread pool reuse causes leaks otherwise
- Stop the app with `kill $(lsof -ti :8080)` to avoid port stuck in TIME_WAIT
