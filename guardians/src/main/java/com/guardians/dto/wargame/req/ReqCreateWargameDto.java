package com.guardians.dto.wargame.req;

import com.guardians.domain.wargame.entity.Difficulty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReqCreateWargameDto {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotNull
    private Difficulty difficulty; // Enum 값 (EASY, MEDIUM, HARD 등)

    @NotNull
    private Integer score;

    @NotNull
    private Long categoryId; // FK - Category 엔티티

    // 어드민 계정이 뚫리거나 실수로 임의 레지스트리를 넣더라도 우리 신뢰 레지스트리 밖의
    // 이미지가 클러스터 안에서 실행되지 못하게 프리픽스를 강제한다.
    @NotBlank
    @Pattern(regexp = "^public\\.ecr\\.aws/i7t0x0a1/gaurdians/.+", message = "신뢰할 수 없는 컨테이너 레지스트리입니다.")
    private String dockerImageUrl;

    private String fileUrl; // 선택 업로드 파일이 있으면

    @NotBlank
    private String flag; // WargameFlag용

    // 출제자로 기록할 유저. 선택 값이며, 생략하면 출제자 없는 워게임으로 등록된다.
    private Long creatorId;
}
