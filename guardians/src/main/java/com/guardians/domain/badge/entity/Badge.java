package com.guardians.domain.badge.entity;

import com.guardians.domain.wargame.entity.Category;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "badges")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;  // 뱃지 이름

    @Column(nullable = false)
    private String description;  // 뱃지 설명

    @Column(name = "true_icon_url")
    private String trueIconUrl;  // 획득했을 때 보여줄 이미지 URL

    @Column(name = "false_icon_url")
    private String falseIconUrl;  // 미획득일 때 보여줄 이미지 URL

    // 이 뱃지가 "카테고리 마스터리" 뱃지인 경우 대상 카테고리. null이면 카테고리와 무관한
    // 뱃지(입문자/퍼스트 블러드 등)다. 이전에는 BadgeFacade의 if 체인이 CategoryType enum
    // 문자열로 뱃지↔카테고리를 고정 연결했는데, 그 연결을 데이터로 옮긴 것이다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_badges_category"))
    private Category category;
}
