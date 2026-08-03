package com.guardians.domain.job.port;

import java.time.LocalDate;

/**
 * 워크넷 Open API 응답 한 건을 표현하는 순수 데이터 객체.
 * externalId는 워크넷의 구인인증번호(wantedAuthNo) — Job.externalId 중복 방지 키로 쓰인다.
 */
public record WorknetJobItem(
        String externalId,
        String companyName,
        String title,
        String location,
        String salary,
        String employmentType,
        String careerLevel,
        LocalDate deadline,
        String sourceUrl
) {
}
