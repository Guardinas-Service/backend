package com.guardians.infrastructure.persistence.wargame;

import com.guardians.domain.wargame.entity.Difficulty;
import com.guardians.domain.wargame.entity.Wargame;
import com.guardians.domain.wargame.port.HotWargameResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface JpaWargameRepository extends JpaRepository<Wargame, Long> {

    @Query("""
        SELECT new com.guardians.domain.wargame.port.HotWargameResult(
            w.id,
            w.title,
            COUNT(sw)
        )
        FROM SolvedWargame sw
        JOIN sw.wargame w
        GROUP BY w.id, w.title
        ORDER BY COUNT(sw) DESC
    """)
    Page<HotWargameResult> findHotWargames(Pageable pageable);

    // creator는 nullable이라 LEFT JOIN이어야 한다. INNER JOIN이면 출제자 없는
    // 기존 워게임이 목록에서 통째로 사라진다.
    @Query("SELECT w FROM Wargame w JOIN FETCH w.category LEFT JOIN FETCH w.creator")
    List<Wargame> findAllWithCategory();

    @Query("SELECT w FROM Wargame w JOIN FETCH w.category LEFT JOIN FETCH w.creator WHERE w.id = :id")
    Optional<Wargame> findByIdWithCategory(@Param("id") Long id);

    long countByDifficulty(Difficulty difficulty);

    // 실제로 워게임이 1개 이상 들어있는 카테고리 이름만. EXPLORER 뱃지가 "빈 카테고리"
    // 때문에 영영 달성 불가능해지는 것을 막기 위해 쓴다.
    @Query("SELECT DISTINCT w.category.name FROM Wargame w")
    List<String> findDistinctCategoryNames();

    // 여기서는 출제자로 필터링하므로 INNER JOIN FETCH가 맞다(출제자 없는 워게임은 애초에 대상이 아님).
    @Query("""
        SELECT w FROM Wargame w
        JOIN FETCH w.category
        JOIN FETCH w.creator c
        WHERE c.id = :creatorId
        ORDER BY w.createdAt DESC
    """)
    List<Wargame> findByCreatorId(@Param("creatorId") Long creatorId);

    @Query("""
        SELECT w FROM Wargame w
        JOIN FETCH w.category c
        WHERE c.name = :categoryName
    """)
    List<Wargame> findByCategoryName(@Param("categoryName") String categoryName);
}
