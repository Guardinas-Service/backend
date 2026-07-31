package com.guardians.application.wargame;

import com.guardians.application.badge.BadgeFacade;
import com.guardians.domain.user.entity.User;
import com.guardians.domain.user.entity.UserStats;
import com.guardians.domain.user.port.UserPort;
import com.guardians.domain.user.port.UserStatsPort;
import com.guardians.domain.wargame.entity.*;
import com.guardians.domain.wargame.port.*;
import com.guardians.domain.wargame.service.WargameDomainService;
import com.guardians.dto.wargame.res.*;
import com.guardians.exception.CustomException;
import com.guardians.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WargameFacade {

    private static final String WARGAME_NAMESPACE = "ns-wargame";
    private static final Duration POD_TTL = Duration.ofMinutes(30);
    private static final Duration POD_EXTENSION = Duration.ofMinutes(10);
    // KubernetesPodAdapter.getPodStatus가 파드 부재/종료를 나타낼 때 쓰는 문자열과 맞춰야 한다.
    private static final String POD_STATUS_NOT_FOUND = "Not Found";
    private static final int URL_TOKEN_BYTES = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final WargamePort wargamePort;
    private final WargameFlagPort wargameFlagPort;
    private final SolvedWargamePort solvedWargamePort;
    private final BookmarkPort bookmarkPort;
    private final WargameLikePort wargameLikePort;
    private final ReviewPort reviewPort;
    private final CategoryPort categoryPort;
    private final KubernetesPodPort kubernetesPodPort;
    private final RunningPodPort runningPodPort;
    private final UserPort userPort;
    private final UserStatsPort userStatsPort;
    private final WargameDomainService wargameDomainService;
    // 타협: 배지 로직을 WargameFacade에 중복하는 것보다 BadgeFacade 의존이 낫다.
    // 개선 방향: 도메인 이벤트(FlagSubmittedEvent) 도입 시 제거 가능
    private final BadgeFacade badgeFacade;

    @Transactional
    public ResWargameListDto createWargame(String title, String description, Difficulty difficulty, int score,
                                           Long categoryId, String dockerImageUrl, String fileUrl, String flag,
                                           Long creatorId, Long adminId) {
        User admin = userPort.findById(adminId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        if (!admin.isAdmin()) {
            throw new CustomException(ErrorCode.PERMISSION_DENIED);
        }

        // 출제자 미지정은 정상 케이스다. 등록자를 자동으로 출제자로 넣지 않는다
        // (관리자가 남을 대신해 등록하는 경우 잘못된 귀속이 된다).
        User creator = (creatorId == null)
                ? null
                : userPort.findById(creatorId)
                        .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        Category category = categoryPort.findById(categoryId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_VALID_ARGUMENT));

        Wargame wargame = Wargame.builder()
                .title(title)
                .description(description)
                .difficulty(difficulty)
                .score(score)
                .dockerImageUrl(dockerImageUrl)
                .fileUrl(fileUrl)
                .category(category)
                .creator(creator)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        wargamePort.save(wargame);

        WargameFlag wargameFlag = WargameFlag.builder()
                .wargame(wargame)
                .flag(flag)
                .build();

        wargameFlagPort.save(wargameFlag);

        return ResWargameListDto.fromEntity(wargame, false, false, false);
    }

    @Transactional
    public void deleteWargame(Long wargameId) {
        Wargame wargame = wargamePort.findById(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.WARGAME_NOT_FOUND));
        wargamePort.delete(wargame);
    }

    @Transactional
    public List<ResWargameListDto> getWargameList(Long userId) {
        return toListDtos(wargamePort.findAllWithCategory(), userId);
    }

    public List<ResCategoryDto> getCategories() {
        return categoryPort.findAll().stream()
                .map(ResCategoryDto::fromEntity)
                .toList();
    }

    public List<ResWargameListDto> getWargamesByCreator(Long viewerUserId, Long creatorId) {
        userPort.findById(creatorId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        return toListDtos(wargamePort.findByCreatorId(creatorId), viewerUserId);
    }

    private List<ResWargameListDto> toListDtos(List<Wargame> wargames, Long viewerUserId) {
        Set<Long> solvedIds;
        Set<Long> bookmarkedIds;
        Set<Long> likedIds;

        if (viewerUserId != null) {
            solvedIds = solvedWargamePort.findWargameIdsByUserId(viewerUserId);
            bookmarkedIds = bookmarkPort.findWargameIdsByUserId(viewerUserId);
            likedIds = wargameLikePort.findWargameIdsByUserId(viewerUserId);
        } else {
            solvedIds = new HashSet<>();
            bookmarkedIds = new HashSet<>();
            likedIds = new HashSet<>();
        }

        return wargames.stream()
                .map(w -> {
                    Long id = w.getId();
                    return ResWargameListDto.fromEntity(
                            w,
                            solvedIds.contains(id),
                            bookmarkedIds.contains(id),
                            likedIds.contains(id)
                    );
                }).toList();
    }

    public ResWargameListDto getWargameById(Long userId, Long wargameId) {
        Wargame wargame = wargamePort.findByIdWithCategory(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.WARGAME_NOT_FOUND));

        boolean solved = false;
        boolean bookmarked = false;
        boolean liked = false;

        if (userId != null) {
            solved = solvedWargamePort.existsByUserIdAndWargameId(userId, wargameId);
            bookmarked = bookmarkPort.existsByUserIdAndWargameId(userId, wargameId);
            liked = wargameLikePort.existsByUserIdAndWargameId(userId, wargameId);
        }

        return ResWargameListDto.fromEntity(wargame, solved, bookmarked, liked);
    }

    @Transactional
    public ResSubmitFlagDto submitFlag(Long userId, Long wargameId, String flag) {
        if (userId == null) throw new CustomException(ErrorCode.NOT_LOGGED_IN);

        User user = userPort.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        Wargame wargame = wargamePort.findById(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.WARGAME_NOT_FOUND));
        WargameFlag wargameFlag = wargameFlagPort.findByWargameId(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.NOT_VALID_ARGUMENT));

        boolean isCorrect = wargameDomainService.isCorrectFlag(wargameFlag.getFlag(), flag);

        if (isCorrect && !solvedWargamePort.existsByUserAndWargame(user, wargame)) {
            try {
                solvedWargamePort.saveAndFlush(SolvedWargame.builder()
                        .user(user)
                        .wargame(wargame)
                        .solvedAt(LocalDateTime.now())
                        .build());
            } catch (DataIntegrityViolationException e) {
                // 동시 제출 레이스: 같은 순간의 다른 요청이 먼저 풀이를 기록했다.
                // 점수/배지를 중복 지급하지 않도록 여기서 정답 응답만 반환한다.
                return ResSubmitFlagDto.builder()
                        .correct(true)
                        .message("정답입니다!")
                        .build();
            }

            long solvedCount = solvedWargamePort.countByUser(user);
            userStatsPort.updateSolvedCount(user.getId(), solvedCount);

            int score = wargame.getScore();
            UserStats stats = userStatsPort.findById(user.getId())
                    .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
            stats.addScore(score);

            badgeFacade.checkAndAssignFirstBloodBadge(user.getId(), wargame.getId());
            badgeFacade.checkAndAssignBadges(user);
        }

        return ResSubmitFlagDto.builder()
                .correct(isCorrect)
                .message(isCorrect ? "정답입니다!" : "틀렸습니다!")
                .build();
    }

    @Transactional
    public boolean toggleBookmark(Long userId, Long wargameId) {
        if (userId == null) throw new CustomException(ErrorCode.NOT_LOGGED_IN);

        User user = userPort.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        Wargame wargame = wargamePort.findById(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.WARGAME_NOT_FOUND));

        return bookmarkPort.findByUserAndWargame(user, wargame)
                .map(existing -> {
                    bookmarkPort.delete(existing);
                    return false;
                })
                .orElseGet(() -> {
                    try {
                        bookmarkPort.saveAndFlush(Bookmark.builder()
                                .user(user)
                                .wargame(wargame)
                                .createdAt(LocalDateTime.now())
                                .build());
                    } catch (DataIntegrityViolationException e) {
                        // 동시 요청 레이스: 다른 요청이 먼저 북마크를 추가했다. 목표 상태(true)는 이미 달성됐다.
                    }
                    return true;
                });
    }

    @Transactional
    public boolean toggleLike(Long userId, Long wargameId) {
        if (userId == null) throw new CustomException(ErrorCode.NOT_LOGGED_IN);

        User user = userPort.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        Wargame wargame = wargamePort.findById(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.WARGAME_NOT_FOUND));

        return wargameLikePort.findByUserAndWargame(user, wargame)
                .map(existing -> {
                    wargameLikePort.delete(existing);
                    wargame.decreaseLikeCount();
                    return false;
                })
                .orElseGet(() -> {
                    try {
                        wargameLikePort.saveAndFlush(WargameLike.builder()
                                .user(user)
                                .wargame(wargame)
                                .createdAt(LocalDateTime.now())
                                .build());
                        wargame.increaseLikeCount();
                    } catch (DataIntegrityViolationException e) {
                        // 동시 요청 레이스: 다른 요청이 먼저 좋아요를 추가했다(그쪽에서 카운트 증가 처리됨).
                        // 목표 상태(true)는 이미 달성됐으므로 중복 증가 없이 성공으로 응답한다.
                    }
                    return true;
                });
    }

    public List<ResReviewListDto> getWargameReviews(Long wargameId) {
        wargamePort.findById(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.WARGAME_NOT_FOUND));

        return reviewPort.findAllByWargameIdOrderByCreatedAtAsc(wargameId).stream()
                .map(ResReviewListDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public ResReviewListDto createReview(Long userId, Long wargameId, String content) {
        User user = userPort.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
        Wargame wargame = wargamePort.findById(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.WARGAME_NOT_FOUND));

        Review review = Review.builder()
                .user(user)
                .wargame(wargame)
                .content(content)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .likeCount(0)
                .build();

        return ResReviewListDto.fromEntity(reviewPort.save(review));
    }

    @Transactional
    public ResReviewListDto updateReview(Long userId, Long reviewId, String content) {
        Review review = reviewPort.findById(reviewId)
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED_ACCESS));

        if (!review.getUser().getId().equals(userId)) {
            throw new CustomException(ErrorCode.UNAUTHORIZED_ACCESS);
        }

        review.updateContent(content);
        return ResReviewListDto.fromEntity(review);
    }

    @Transactional
    public void deleteReview(Long userId, Long reviewId) {
        Review review = reviewPort.findById(reviewId)
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED_ACCESS));

        if (!review.getUser().getId().equals(userId)) {
            throw new CustomException(ErrorCode.UNAUTHORIZED_ACCESS);
        }

        reviewPort.delete(review);
    }

    public List<ResHotWargameDto> getHotWargames() {
        Pageable top10 = PageRequest.of(0, 10);
        return wargamePort.findHotWargames(top10).getContent().stream()
                .map(r -> new ResHotWargameDto(r.getWargameId(), r.getTitle(), r.getSolveCount()))
                .collect(Collectors.toList());
    }

    public List<ResUserStatusDto> getActiveUsersByWargame(Long wargameId) {
        List<RunningPodInfo> pods = kubernetesPodPort.getRunningPodsByWargameId(wargameId, WARGAME_NAMESPACE);

        return pods.stream().map(pod -> {
            String[] parts = pod.podName().split("-");

            Long podUserId;
            try {
                podUserId = Long.parseLong(parts[1]);
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                return null;
            }

            User user = userPort.findById(podUserId).orElse(null);
            if (user == null) return null;

            return new ResUserStatusDto(user.getUsername(), pod.creationTimestamp(), false);
        }).filter(Objects::nonNull).toList();
    }

    public String getWargameFlag(Long wargameId) {
        WargameFlag wargameFlag = wargameFlagPort.findByWargameId(wargameId)
                .orElseThrow(() -> new CustomException(ErrorCode.INVALID_PASSWORD));
        return wargameFlag.getFlag();
    }

    @Transactional
    public Map<String, String> startWargamePod(Long userId, Long wargameId) {
        Optional<RunningPod> existing = runningPodPort.findByUserIdAndPodType(userId, PodType.WARGAME);
        if (existing.isPresent()) {
            RunningPod running = existing.get();
            if (isPodAlive(running.getPodName())) {
                if (!running.getWargameId().equals(wargameId)) {
                    throw new CustomException(ErrorCode.WARGAME_POD_ALREADY_RUNNING);
                }
                return Map.of(
                        "podName", running.getPodName(),
                        "url", publicUrl(running.getUrlToken()),
                        "expiresAt", toIso(running.getExpiresAt())
                );
            }
            // 파드가 이미 죽었다면(퇴거/OOM/activeDeadlineSeconds) 추적 행만 유령으로 남아
            // 1인 1파드 제한에 사용자가 영구히 갇힌다. 딸린 Kali까지 정리하고 새로 만든다.
            runningPodPort.deleteByUserIdAndPodType(userId, PodType.WARGAME);
            stopKaliPodTargeting(userId, running.getWargameId());
        }

        String podName = "wargame-" + userId + "-" + wargameId;
        String urlToken = generateUrlToken();
        LocalDateTime now = LocalDateTime.now();

        // 동시에 들어온 중복 요청이 둘 다 실제 K8s 파드까지 만들어버리는 것을 막기 위해,
        // (user_id, pod_type) 유니크 제약으로 슬롯을 먼저 선점한 뒤에 파드를 생성한다.
        // 순서를 바꾸면 레이스에서 진 요청도 이미 고아 파드를 만든 뒤에야 409를 받게 된다.
        RunningPod saved = saveOrConflict(RunningPod.builder()
                .userId(userId)
                .podType(PodType.WARGAME)
                .wargameId(wargameId)
                .podName(podName)
                .urlToken(urlToken)
                .startedAt(now)
                .expiresAt(now.plus(POD_TTL))
                .build(), ErrorCode.WARGAME_POD_ALREADY_RUNNING);

        try {
            kubernetesPodPort.createWargamePod(podName, wargameId, userId, WARGAME_NAMESPACE, urlToken);
        } catch (RuntimeException e) {
            runningPodPort.deleteByUserIdAndPodType(userId, PodType.WARGAME);
            throw e;
        }

        return Map.of(
                "podName", podName,
                "url", publicUrl(saved.getUrlToken()),
                "expiresAt", toIso(saved.getExpiresAt())
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Map<String, Object> stopWargamePod(Long userId, Long wargameId) {
        // 요청 파라미터로 파드명을 재조립하면, 엉뚱한 wargameId로 들어온 stop 요청이
        // 실제로 돌고 있는 다른 워게임의 추적 행을 지워 파드를 미아로 만든다. 행을 먼저 검증한다.
        RunningPod running = runningPodPort.findByUserIdAndPodType(userId, PodType.WARGAME)
                .filter(pod -> pod.getWargameId().equals(wargameId))
                .orElseThrow(() -> new CustomException(ErrorCode.POD_NOT_RUNNING));

        String podName = running.getPodName();
        boolean deleted = kubernetesPodPort.deleteWargamePod(podName, WARGAME_NAMESPACE);

        runningPodPort.deleteByUserIdAndPodType(userId, PodType.WARGAME);
        stopKaliPodTargeting(userId, wargameId);

        String url = publicUrl(running.getUrlToken());
        if (deleted) {
            return Map.of("podName", podName, "url", url);
        } else {
            return Map.of("podName", podName);
        }
    }

    public Map<String, Object> getWargamePodStatus(Long userId, Long wargameId) {
        String podName = "wargame-" + userId + "-" + wargameId;
        PodStatus status = kubernetesPodPort.getPodStatus(podName, WARGAME_NAMESPACE);
        Optional<RunningPod> running = runningPodPort.findByUserIdAndPodType(userId, PodType.WARGAME)
                .filter(pod -> pod.getWargameId().equals(wargameId));

        Map<String, Object> result = new HashMap<>();
        result.put("status", Optional.ofNullable(status.status()).orElse("UNKNOWN"));
        result.put("url", running.map(pod -> publicUrl(pod.getUrlToken())).orElse(""));
        result.put("expiresAt", running.map(pod -> toIso(pod.getExpiresAt())).orElse(""));
        return result;
    }

    @Transactional
    public Map<String, String> startKaliPod(Long userId) {
        Optional<RunningPod> existingKali = runningPodPort.findByUserIdAndPodType(userId, PodType.KALI);
        if (existingKali.isPresent()) {
            RunningPod running = existingKali.get();
            return Map.of(
                    "url", publicUrl(running.getUrlToken()),
                    "expiresAt", toIso(running.getExpiresAt()),
                    "internalTarget", kubernetesPodPort.internalServiceDns(userId, running.getWargameId(), WARGAME_NAMESPACE)
            );
        }

        RunningPod target = runningPodPort.findByUserIdAndPodType(userId, PodType.WARGAME)
                .orElseThrow(() -> new CustomException(ErrorCode.NO_ACTIVE_WARGAME_TARGET));

        String urlToken = generateUrlToken();
        LocalDateTime now = LocalDateTime.now();

        // startWargamePod과 동일한 이유로 K8s 파드 생성보다 DB 슬롯 선점을 먼저 한다.
        RunningPod saved = saveOrConflict(RunningPod.builder()
                .userId(userId)
                .podType(PodType.KALI)
                .wargameId(target.getWargameId())
                .podName("kali-" + userId)
                .urlToken(urlToken)
                .startedAt(now)
                .expiresAt(now.plus(POD_TTL))
                .build(), ErrorCode.KALI_POD_ALREADY_RUNNING);

        try {
            kubernetesPodPort.createKaliPod(userId, WARGAME_NAMESPACE, target.getPodName(), urlToken);
        } catch (RuntimeException e) {
            runningPodPort.deleteByUserIdAndPodType(userId, PodType.KALI);
            throw e;
        }

        return Map.of(
                "url", publicUrl(saved.getUrlToken()),
                "expiresAt", toIso(saved.getExpiresAt()),
                "internalTarget", kubernetesPodPort.internalServiceDns(userId, target.getWargameId(), WARGAME_NAMESPACE)
        );
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean stopKaliPod(Long userId) {
        boolean deleted = kubernetesPodPort.deleteKaliPod(userId, WARGAME_NAMESPACE);
        runningPodPort.deleteByUserIdAndPodType(userId, PodType.KALI);
        return deleted;
    }

    public Map<String, Object> getKaliPodStatus(Long userId) {
        PodStatus status = kubernetesPodPort.getKaliPodStatus(userId, WARGAME_NAMESPACE);
        Optional<RunningPod> running = runningPodPort.findByUserIdAndPodType(userId, PodType.KALI);

        Map<String, Object> result = new HashMap<>();
        result.put("status", Optional.ofNullable(status.status()).orElse("UNKNOWN"));
        result.put("url", running.map(pod -> publicUrl(pod.getUrlToken())).orElse(""));
        result.put("expiresAt", running.map(pod -> toIso(pod.getExpiresAt())).orElse(""));
        result.put("internalTarget", running
                .map(pod -> kubernetesPodPort.internalServiceDns(userId, pod.getWargameId(), WARGAME_NAMESPACE))
                .orElse(""));
        return result;
    }

    @Transactional
    public Map<String, String> extendWargamePod(Long userId, Long wargameId) {
        RunningPod running = runningPodPort.findByUserIdAndPodType(userId, PodType.WARGAME)
                .filter(pod -> pod.getWargameId().equals(wargameId))
                .orElseThrow(() -> new CustomException(ErrorCode.POD_NOT_RUNNING));

        return Map.of("podName", running.getPodName(), "expiresAt", extend(running));
    }

    @Transactional
    public Map<String, String> extendKaliPod(Long userId) {
        RunningPod running = runningPodPort.findByUserIdAndPodType(userId, PodType.KALI)
                .orElseThrow(() -> new CustomException(ErrorCode.POD_NOT_RUNNING));

        return Map.of("podName", running.getPodName(), "expiresAt", extend(running));
    }

    private String extend(RunningPod running) {
        LocalDateTime now = LocalDateTime.now();
        // 리퍼 주기(1분)에 걸친 파드는 만료 시각이 이미 과거일 수 있으므로 현재 시각을 하한으로 삼는다.
        LocalDateTime base = running.getExpiresAt().isAfter(now) ? running.getExpiresAt() : now;
        LocalDateTime extended = base.plus(POD_EXTENSION);

        // 무제한 연장을 허용하면 kubelet이 activeDeadlineSeconds로 파드를 죽인 뒤에도
        // 추적 행은 미래 만료 시각을 들고 살아남아 리퍼에게 영영 안 보이게 된다.
        if (extended.isAfter(running.getStartedAt().plus(KubernetesPodPort.POD_MAX_LIFETIME))) {
            throw new CustomException(ErrorCode.POD_MAX_LIFETIME_EXCEEDED);
        }

        running.setExpiresAt(extended);
        runningPodPort.save(running);
        return toIso(extended);
    }

    private RunningPod saveOrConflict(RunningPod pod, ErrorCode onConflict) {
        try {
            return runningPodPort.save(pod);
        } catch (DataIntegrityViolationException e) {
            // (user_id, pod_type) 유니크 제약 위반 = 동시 요청 경쟁에서 진 쪽. 500 대신 409로 돌려준다.
            throw new CustomException(onConflict);
        }
    }

    private boolean isPodAlive(String podName) {
        return !POD_STATUS_NOT_FOUND.equals(kubernetesPodPort.getPodStatus(podName, WARGAME_NAMESPACE).status());
    }

    // LocalDateTime.toString()은 오프셋이 없어 클라이언트가 자기 로컬 시간대 기준으로 해석해버린다.
    // 서버 컨테이너 TZ와 무관하게 같은 순간을 가리키도록 절대 시각으로 직렬화한다.
    private String toIso(LocalDateTime dt) {
        return dt.atZone(ZoneId.systemDefault()).toInstant().toString();
    }

    private void stopKaliPodTargeting(Long userId, Long wargameId) {
        runningPodPort.findByUserIdAndPodType(userId, PodType.KALI)
                .filter(kali -> kali.getWargameId().equals(wargameId))
                .ifPresent(kali -> {
                    kubernetesPodPort.deleteKaliPod(userId, WARGAME_NAMESPACE);
                    runningPodPort.deleteByUserIdAndPodType(userId, PodType.KALI);
                });
    }

    private String publicUrl(String urlToken) {
        return "https://" + urlToken + KubernetesPodPort.WARGAME_DOMAIN_SUFFIX;
    }

    // 공개 URL을 추측으로 열거할 수 없게 하는 값이므로 반드시 SecureRandom이어야 한다.
    // 소문자 16진수 32자(128비트) — DNS 레이블 문법(소문자 영숫자)에 그대로 맞는다.
    private String generateUrlToken() {
        byte[] bytes = new byte[URL_TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
