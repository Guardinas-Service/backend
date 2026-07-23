<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# controller

## Purpose
Unit tests for a subset of the `main` controllers, using Mockito + standalone `MockMvc` (no full Spring context).

## Key Files
| File | Description |
|------|--------------|
| WargameControllerTest.java | Tests `WargameController` list/detail/submit-flag endpoints. **Stale**: `@Mock`s `WargameService`, `KubernetesPodService`, `KubernetesKaliPodServiceImpl` (`com.guardians.service.wargame.*`) — these classes were deleted in the DDD/Facade refactor (see `../../../../../../../REFACTORING_REPORT.md` §5.1) and `WargameController` in `main` now takes a single `WargameFacade` dependency. This test will not compile against current `main` sources until it's rewritten to mock `WargameFacade` |
| CommentControllerTest.java | Tests `CommentController` |
| DashboardControllerTest.java | Tests `DashboardController` |
| JobControllerTest.java | Tests `JobController` |
| MypageControllerTest.java | Tests `MypageController` |
| QnaControllerTest.java | Tests `QnaController` |
| UserControllerTest.java | Tests `UserController` |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Before running the full test suite, check whether `WargameControllerTest.java` has been fixed — if it still references `com.guardians.service.wargame.*`, `./gradlew test` (and `./gradlew build`, which compiles tests) will fail at compilation. When updating it, mock `application.wargame.WargameFacade` instead of the three deleted service classes, matching the pattern already used successfully in the other test files in this directory. Verify the other controller test files (`CommentControllerTest`, etc.) mock the corresponding `*Facade` class, not a pre-refactor `*Service`, before trusting them as up to date.

### Testing Requirements
Run via `./gradlew test`. Uses `@ExtendWith(MockitoExtension.class)`, `@Mock`/`@InjectMocks`, and `MockMvcBuilders.standaloneSetup(controller).build()` — these are isolated unit tests, not `@SpringBootTest` integration tests, so no real DB/Redis/Vault connectivity is required to run them (once compiling).

### Common Patterns
Given/when/then via Mockito `BDDMockito.given(...)`, assertions via `MockMvcResultMatchers.jsonPath(...)` against the `$.result.*` shape produced by `dto.common.ResWrapper`.

## Dependencies

### Internal
Targets classes in `../../../../../main/java/com/guardians/controller/` and (should) mock classes in `../../../../../main/java/com/guardians/application/`.

### External
JUnit 5, Mockito, Spring Test (`MockMvc`), Jackson `ObjectMapper`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
