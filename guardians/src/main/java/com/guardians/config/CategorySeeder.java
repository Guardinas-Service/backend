package com.guardians.config;

import com.guardians.domain.badge.entity.Badge;
import com.guardians.domain.badge.entity.BadgeType;
import com.guardians.domain.badge.port.BadgePort;
import com.guardians.domain.wargame.entity.Category;
import com.guardians.domain.wargame.port.CategoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 카테고리 생성 API가 없어서(관리자 엔드포인트 자체가 없음) 부팅 시 필요한 카테고리를 보장한다.
 * 이름으로 있으면 넘어가고 없으면 만들기만 한다 — 기존 행은 이름 변경/삭제하지 않는다.
 * (워게임이 참조 중인 Category를 지우면 그 워게임의 FK가 깨지기 때문이다.)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CategorySeeder implements ApplicationRunner {

    // 카테고리를 5개로 유지하는 것이 핵심이다. 기존 마스터리 뱃지가 5개라 1:1로 대응되고,
    // 레이더 축 개수도 그대로다. 각 카테고리는 워게임을 3개 이상 갖는데, 마스터리 뱃지가
    // "해당 카테고리 3문제 해결"을 요구하므로 3개 미만이면 그 뱃지는 달성 불가능해진다.
    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>() {{
        put("Injection", "인젝션 — SQL/NoSQL/커맨드 인젝션, SSTI 등 입력값이 명령·쿼리로 해석되는 취약점");
        put("XSS", "크로스 사이트 스크립팅 — 클라이언트 측 스크립트 삽입");
        put("Auth & Access Control", "인증/접근 제어 — 무차별 대입, 취약한 JWT, IDOR, LFI 등 권한·인증 우회");
        put("Crypto & Forensics", "암호학/포렌식 — 고전 암호, RSA, 스테가노그래피");
        put("Server-Side Exploitation", "서버 사이드 익스플로잇 — 파일 업로드, 역직렬화, SSRF, 포맷 스트링");
    }};

    /**
     * 카테고리 마스터리 뱃지 ↔ 카테고리 연결. 예전에는 BadgeFacade의 if 체인이 이 연결을
     * 코드로 들고 있었고, 이제는 badges.category_id가 들고 있다.
     * 이미 연결된 뱃지는 절대 덮어쓰지 않으므로 운영 중 수동 변경이 우선한다.
     */
    private static final Map<BadgeType, String> BADGE_CATEGORY = new LinkedHashMap<>() {{
        put(BadgeType.WEB_HACKER, "Injection");
        put(BadgeType.LEAK_INTRUDER, "XSS");
        put(BadgeType.BRUTE_FORCER, "Auth & Access Control");
        put(BadgeType.CRYPTO_BREAKER, "Crypto & Forensics");
        // 의미상 살짝 어긋나지만(디지털 추적자 = 포렌식 뉘앙스) 팀 확인 완료.
        put(BadgeType.DIGITAL_TRACKER, "Server-Side Exploitation");
    }};

    private final CategoryPort categoryPort;
    private final BadgePort badgePort;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        CATEGORIES.forEach((name, description) -> {
            if (categoryPort.findByName(name).isPresent()) return;

            categoryPort.save(Category.builder()
                    .name(name)
                    .description(description)
                    .build());
            log.info("카테고리 생성: {}", name);
        });

        linkMasteryBadges();
    }

    private void linkMasteryBadges() {
        BADGE_CATEGORY.forEach((badgeType, categoryName) -> {
            Badge badge = badgePort.findByName(badgeType.getDisplayName()).orElse(null);
            // 뱃지 행 자체가 아직 없을 수 있다(뱃지도 시드 장치가 없음). 그 경우 조용히 넘어간다.
            if (badge == null || badge.getCategory() != null) return;

            categoryPort.findByName(categoryName).ifPresent(category -> {
                badge.setCategory(category);
                badgePort.save(badge);
                log.info("마스터리 뱃지 연결: {} -> {}", badge.getName(), categoryName);
            });
        });
    }
}
