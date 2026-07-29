package com.guardians.dto.wargame.res;

import com.guardians.domain.user.entity.User;
import com.guardians.domain.wargame.entity.Difficulty;
import com.guardians.domain.wargame.entity.Wargame;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ResWargameListDto {

    // 기본 정보
    private Long id;
    private String title;
    private String description;
    private String fileUrl;
    private String dockerImageUrl;
    private int likeCount;
    private int score;

    // 분류 및 난이도
    private Long category;
    private String categoryName;
    private Difficulty difficulty;

    // 시간 정보
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 출제자 (이 기능 이전에 등록된 워게임은 출제자가 없어 전부 null)
    private Long creatorId;
    private String creatorUsername;
    private String creatorProfileImageUrl;

    // 유저 기준 상태
    private boolean solved;
    private boolean bookmarked;
    private boolean liked;

    public static ResWargameListDto fromEntity(Wargame wargame, boolean solved, boolean bookmarked, boolean liked) {
        User creator = wargame.getCreator();
        return ResWargameListDto.builder()
                .id(wargame.getId())
                .title(wargame.getTitle())
                .description(wargame.getDescription())
                .fileUrl(wargame.getFileUrl())
                .dockerImageUrl(wargame.getDockerImageUrl())
                .likeCount(wargame.getLikeCount())
                .score(wargame.getScore())
                .category(wargame.getCategory().getId())
                .categoryName(wargame.getCategory().getName())
                .difficulty(wargame.getDifficulty())
                .createdAt(wargame.getCreatedAt())
                .updatedAt(wargame.getUpdatedAt())
                .creatorId(creator == null ? null : creator.getId())
                .creatorUsername(creator == null ? null : creator.getUsername())
                .creatorProfileImageUrl(creator == null ? null : creator.getProfileImageUrl())
                .solved(solved)
                .bookmarked(bookmarked)
                .liked(liked)
                .build();
    }
}
