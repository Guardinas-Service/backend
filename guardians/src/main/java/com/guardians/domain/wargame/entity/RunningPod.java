package com.guardians.domain.wargame.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "running_pods",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_running_pods_user_type",
                        columnNames = {"user_id", "pod_type"}
                ),
                @UniqueConstraint(
                        name = "uk_running_pods_url_token",
                        columnNames = {"url_token"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunningPod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "pod_type", nullable = false)
    private PodType podType;

    @Column(name = "wargame_id", nullable = false)
    private Long wargameId;

    @Column(name = "pod_name", nullable = false)
    private String podName;

    // 공개 URL의 서브도메인. 추측 가능한 {wargameId}-{userId} 대신 쓰이는 값이라
    // 이 파드 인스턴스가 사는 동안(연장 포함) 절대 바뀌면 안 된다.
    @Column(name = "url_token", nullable = false)
    private String urlToken;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
}
