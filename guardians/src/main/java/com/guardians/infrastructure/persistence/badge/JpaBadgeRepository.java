package com.guardians.infrastructure.persistence.badge;

import com.guardians.domain.badge.entity.Badge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

interface JpaBadgeRepository extends JpaRepository<Badge, Long> {
    Optional<Badge> findByName(String name);

    // 마스터리 판정에서 뱃지마다 category를 건드리므로 미리 당겨온다(N+1 방지).
    // category는 nullable이라 LEFT JOIN이어야 카테고리 없는 뱃지가 빠지지 않는다.
    @Query("SELECT b FROM Badge b LEFT JOIN FETCH b.category")
    List<Badge> findAllWithCategory();
}
