<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# controller

## Purpose
The HTTP entry-point layer. Every class is a thin `@RestController` that extracts request/session data, calls exactly one `application.*Facade` method, and wraps the result in `dto.common.ResWrapper`. No business logic lives here.

## Key Files
| File | `@RequestMapping` | Description |
|------|--------------------|--------------|
| WargameController.java | `/api/wargames` | CRUD for wargames (admin-only create/delete/flag-view via `SessionUtil.requireAdmin`), flag submission, bookmark/like toggles, reviews, hot-wargames list, active-user list, and Kubernetes pod lifecycle (`/start`, `/stop`, `/status`, plus `/kali/*` for a shared Kali Linux instance) |
| BoardController.java | `/api/boards` | Free/community board CRUD, like toggle, hot-boards list |
| CommentController.java | `/api/boards/{boardId}/comments` | Comments on board posts |
| QnaController.java | `/api/qna` | Question/Answer CRUD tied to a wargame |
| UserController.java | `/api/users` | Signup, login/logout, email verification (via `AuthFacade`), profile update, password change/reset, admin user list/role update/delete |
| MypageController.java | `/api/users/{userId}` | "My page" aggregate views (profile, solved problems, bookmarks, boards, reviews) — delegates to `RankingFacade` |
| DashboardController.java | `/api/users/{userId}/dashboard` | Radar chart, score trend, solved timeline — delegates to `RankingFacade` |
| RankingController.java | `/api/ranking` | Global leaderboard/rank endpoints — delegates to `RankingFacade` |
| BadgeController.java | `/api/users/{userId}/badges` | Badge list (all + earned) — delegates to `BadgeFacade` |
| JobController.java | `/api/jobs` | Job postings CRUD (admin-gated writes) |
| HealthCheckController.java | `/api/admin/health` | Exposes `service.admin.HealthCheckService` checks for ArgoCD/Harbor/Grafana/Jenkins |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- Class name must end in `Controller` — `aop.ExecutionTimeLogger`'s pointcut matches on that suffix.
- Auth pattern: pull `HttpSession` (or `HttpServletRequest` then `request.getSession(false)` for optional-auth endpoints), call the relevant `util.SessionUtil.require*`/`get*OrNull` method, pass the resulting `userId` into the Facade call — never read/trust a `role` claim from anywhere other than `SessionUtil`.
- Response pattern: always return `ResponseEntity.ok(ResWrapper.resSuccess(message, data))` or `ResWrapper.resList(message, list, list.size())` for collections; let `exception.GlobalExceptionHandler` handle error responses by throwing `CustomException` rather than building `ErrorResult` manually.
- Validate request bodies with `@RequestBody @Valid <ReqXxxDto>`.

### Testing Requirements
Only a handful of controllers have tests under `../../../../test/java/com/guardians/controller/` using standalone `MockMvc`. Note `WargameControllerTest` currently mocks pre-refactor service classes that no longer exist in `main` — see `../../../../test/java/com/guardians/controller/AGENTS.md`.

### Common Patterns
`@RestController @RequiredArgsConstructor @RequestMapping("/api/...")`, single injected `*Facade`, `SessionUtil` for auth, `ResWrapper` for responses.

## Dependencies

### Internal
Every controller depends on exactly one class from `../application/` (its Facade), classes from `../dto/`, `../dto/common/ResWrapper`, and `../util/SessionUtil`.

### External
Spring Web MVC (`@RestController`, `@RequestMapping`, etc.), Jakarta Servlet API (`HttpSession`, `HttpServletRequest`), Jakarta Validation (`@Valid`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
