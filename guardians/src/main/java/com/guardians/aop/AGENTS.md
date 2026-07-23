<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# aop

## Purpose
Cross-cutting AOP aspects. Currently a single aspect that logs execution time for every controller method.

## Key Files
| File | Description |
|------|--------------|
| ExecutionTimeLogger.java | `@Aspect @Component`; `@Around("execution(* com.guardians..*Controller.*(..))")` wraps every method on any class whose name ends in `Controller`, logging `[<signature>] 실행 시간: <ms>ms` at INFO level |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
The pointcut is name-based (`*Controller`), not annotation-based — any new controller class must be named `*Controller` to be picked up automatically, no extra annotation needed. `spring-boot-starter-aop` must remain on the classpath (`build.gradle`) for this to function.

### Testing Requirements
No dedicated tests; verify by checking log output when hitting any controller endpoint.

### Common Patterns
Single `@Around` advice using `ProceedingJoinPoint`.

## Dependencies

### Internal
Applies to all classes in `../controller/`.

### External
AspectJ (`org.aspectj.lang.*`), SLF4J.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
