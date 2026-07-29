<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# wargame

## Purpose
JPA persistence adapters for the wargame (CTF challenge) domain: wargames themselves, categories, flags, likes, bookmarks, solved-history, and reviews.

## Key Files
| File | Description |
|------|-------------|
| `WargameAdapter.java` | Implements `domain/wargame/port/WargamePort`. `findAllWithCategory()`, `findById(id)`, `findByIdWithCategory(id)`, `findByCategoryName(name)`, `findByCreatorId(creatorId)`, `findHotWargames(Pageable)` (returns `Page<HotWargameResult>`), `save`, `delete`. |
| `JpaWargameRepository.java` | `extends JpaRepository<Wargame, Long>` with `@Query`/derived methods for category joins, creator lookup, and hot-wargame ranking. `Wargame.creator` is nullable, so list/detail queries use `LEFT JOIN FETCH w.creator` — an inner join would silently drop every pre-attribution wargame. `open-in-view: false`, so anything reaching `ResWargameListDto.fromEntity` must have creator fetched eagerly. |
| `CategoryAdapter.java` / `JpaCategoryRepository.java` | Wargame category CRUD. |
| `WargameFlagAdapter.java` / `JpaWargameFlagRepository.java` | Flag storage/lookup for submission validation. |
| `WargameLikeAdapter.java` / `JpaWargameLikeRepository.java` | Per-user wargame like tracking. |
| `BookmarkAdapter.java` / `JpaBookmarkRepository.java` | Per-user wargame bookmark tracking. |
| `SolvedWargameAdapter.java` / `JpaSolvedWargameRepository.java` | Per-user solved-wargame history (feeds dashboard/mypage stats). |
| `ReviewAdapter.java` / `JpaReviewRepository.java` | Wargame review CRUD. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- Keep `*Adapter` classes thin — delegate straight to the corresponding `Jpa*Repository`; flag-comparison, scoring, and solve-tracking business logic belongs in `../../../domain/wargame/service` or `../../../application`, not here.
- `WargameFlagAdapter` handles submitted-flag lookups — never log or expose the stored flag value in any adapter method.
- `findHotWargames` returns a `Page<HotWargameResult>` (a projection, not the `Wargame` entity directly) — follow this pattern for other aggregate/ranked queries rather than loading full entities and computing in Java.

### Testing Requirements
No dedicated tests; `@DataJpaTest` slice tests would be reasonable candidates, especially for the hot-wargame ranking query.

### Common Patterns
`@Repository @RequiredArgsConstructor class XAdapter implements XPort { private final JpaXRepository jpa; ... }`.

## Dependencies

### Internal
Implements the various `../../../domain/wargame/port/*` interfaces. Backs `../../../dto/wargame/res/*`, `../../../dto/mypage/res/ResSolvedDto`/`ResBookmarkDto`, and `../../../infrastructure/kubernetes/KubernetesPodAdapter` (via `WargamePort`) construction.

### External
Spring Data JPA.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
