package com.guardians.application.badge;

import com.guardians.domain.badge.entity.Badge;
import com.guardians.domain.badge.entity.BadgeType;
import com.guardians.domain.badge.entity.UserBadge;
import com.guardians.domain.badge.port.BadgePort;
import com.guardians.domain.badge.port.UserBadgePort;
import com.guardians.domain.user.entity.User;
import com.guardians.domain.user.port.UserPort;
import com.guardians.domain.wargame.entity.Category;
import com.guardians.domain.wargame.entity.Difficulty;
import com.guardians.domain.wargame.port.SolvedWargamePort;
import com.guardians.domain.wargame.port.WargamePort;
import com.guardians.dto.badge.res.ResUserBadgeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BadgeFacade {

    private static final long CATEGORY_MASTERY_THRESHOLD = 3;

    private final BadgePort badgePort;
    private final UserBadgePort userBadgePort;
    private final UserPort userPort;
    private final SolvedWargamePort solvedWargamePort;
    private final WargamePort wargamePort;

    @Transactional
    public List<ResUserBadgeDto> getAllBadgesWithUserStatus(Long userId) {
        User user = userPort.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        checkAndAssignBadges(user);

        List<UserBadge> userBadges = userBadgePort.findByUser(user);
        List<Long> earnedBadgeIds = userBadges.stream()
                .map(ub -> ub.getBadge().getId())
                .collect(Collectors.toList());

        return badgePort.findAll().stream()
                .map(badge -> ResUserBadgeDto.builder()
                        .id(badge.getId())
                        .name(badge.getName())
                        .description(badge.getDescription())
                        .trueIconUrl(badge.getTrueIconUrl())
                        .falseIconUrl(badge.getFalseIconUrl())
                        .earned(earnedBadgeIds.contains(badge.getId()))
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public List<ResUserBadgeDto> getEarnedBadges(Long userId) {
        User user = userPort.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return userBadgePort.findByUser(user).stream()
                .map(userBadge -> {
                    var badge = userBadge.getBadge();
                    return ResUserBadgeDto.builder()
                            .id(badge.getId())
                            .name(badge.getName())
                            .description(badge.getDescription())
                            .trueIconUrl(badge.getTrueIconUrl())
                            .falseIconUrl(badge.getFalseIconUrl())
                            .earned(true)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void checkAndAssignBadges(User user) {
        Long userId = user.getId();
        Set<String> owned = userBadgePort.findByUserWithBadge(user).stream()
                .map(ub -> ub.getBadge().getName())
                .collect(Collectors.toSet());

        long totalSolved = solvedWargamePort.countByUser(user);

        if (totalSolved >= 1 && !owned.contains(BadgeType.BEGINNER.getDisplayName())) {
            assignBadgeIfNeeded(userId, BadgeType.BEGINNER);
        }

        if (totalSolved >= 5 && !owned.contains(BadgeType.WARGAME_MASTER.getDisplayName())) {
            assignBadgeIfNeeded(userId, BadgeType.WARGAME_MASTER);
        }

        // "HARD 문제를 전부 풀었는가". 예전에는 리터럴 3이었는데 카탈로그에 HARD가 1개뿐이라
        // 아무도 달성할 수 없었다. 카탈로그에서 개수를 세면 문제가 늘어도 자동으로 따라간다.
        // hardTotal == 0이면 hardSolved >= 0이 항상 참이라 전원 지급되므로 반드시 걸러야 한다.
        long hardTotal = wargamePort.countByDifficulty(Difficulty.HARD);
        long hardSolved = solvedWargamePort.countByUserAndWargameDifficulty(user, Difficulty.HARD);
        if (hardTotal > 0 && hardSolved >= hardTotal
                && !owned.contains(BadgeType.HELL_SURVIVOR.getDisplayName())) {
            assignBadgeIfNeeded(userId, BadgeType.HELL_SURVIVOR);
        }

        Map<String, Long> categoryCountMap = solvedWargamePort.countSolvedByCategory(userId).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1]
                ));

        // 카테고리 마스터리 뱃지: 어떤 카테고리를 대상으로 하는지는 Badge.category(DB)가 결정한다.
        // 카테고리를 추가/개편해도 이 코드는 그대로고, badges.category_id만 연결하면 된다.
        for (Badge badge : badgePort.findAllWithCategory()) {
            Category target = badge.getCategory();
            if (target == null || owned.contains(badge.getName())) continue;

            if (categoryCountMap.getOrDefault(target.getName(), 0L) >= CATEGORY_MASTERY_THRESHOLD) {
                award(userId, badge);
            }
        }

        // EXPLORER: "모든 카테고리를 1개 이상 풀었는가". 여기서 '모든 카테고리'는
        // Category 테이블 전체가 아니라 실제로 워게임이 들어있는 카테고리만이다.
        // 워게임이 0개인 카테고리(구 카테고리 잔존, 신규 시드 직후 등)를 포함시키면
        // 아무도 달성할 수 없는 뱃지가 되기 때문이다.
        List<String> populatedCategories = wargamePort.findDistinctCategoryNames();
        if (!populatedCategories.isEmpty()
                && categoryCountMap.keySet().containsAll(populatedCategories)
                && !owned.contains(BadgeType.EXPLORER.getDisplayName())) {
            assignBadgeIfNeeded(userId, BadgeType.EXPLORER);
        }

        boolean solved7Days = solvedWargamePort.checkSolved7DaysInARow(userId);
        if (solved7Days && !owned.contains(BadgeType.DAILY_GRINDER.getDisplayName())) {
            assignBadgeIfNeeded(userId, BadgeType.DAILY_GRINDER);
        }
    }

    @Transactional
    public void checkAndAssignFirstBloodBadge(Long userId, Long wargameId) {
        User user = userPort.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        boolean hasFirstBlood = userBadgePort.existsByUserAndBadgeName(user, BadgeType.FIRST_BLOOD.getDisplayName());

        if (hasFirstBlood) {
            return;
        }

        List<Long> firstSolverList = solvedWargamePort.findFirstSolverByWargameId(wargameId, PageRequest.of(0, 1));

        if (firstSolverList.isEmpty()) {
            return;
        }
        Long firstSolverId = firstSolverList.get(0);

        if (Objects.equals(firstSolverId, userId)) {
            assignBadgeIfNeeded(userId, BadgeType.FIRST_BLOOD);
        }
    }

    @Transactional
    public void assignBadgeIfNeeded(Long userId, BadgeType badgeType) {
        Badge badge = badgePort.findByName(badgeType.getDisplayName())
                .orElseThrow(() -> new IllegalArgumentException("Badge not found: " + badgeType.getDisplayName()));

        award(userId, badge);
    }

    @Transactional
    public void award(Long userId, Badge badge) {
        User user = userPort.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (userBadgePort.existsByUserAndBadge(user, badge)) return;

        UserBadge userBadge = UserBadge.builder()
                .user(user)
                .badge(badge)
                .awardedAt(LocalDateTime.now())
                .build();

        userBadgePort.save(userBadge);
    }
}
