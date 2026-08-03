package com.guardians.infrastructure.worknet;

import com.guardians.domain.job.port.WorknetJobItem;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WorknetJobAdapterTest {

    private static final String SAMPLE_XML = """
            <result>
              <wantedRoot>
                <total>2</total>
                <wanted>
                  <wantedAuthNo>12345678</wantedAuthNo>
                  <company>가디언즈시큐리티</company>
                  <title>정보보안 담당자 채용</title>
                  <sal>회사내규에 따름</sal>
                  <region>서울 강남구</region>
                  <closeDt>2026-12-31</closeDt>
                  <regDt>2026-07-01</regDt>
                  <wantedInfoUrl>https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=12345678</wantedInfoUrl>
                  <empTpNm>정규직</empTpNm>
                  <career>경력무관</career>
                </wanted>
                <wanted>
                  <wantedAuthNo>87654321</wantedAuthNo>
                  <company>가디언즈클라우드</company>
                  <title>클라우드 엔지니어 채용</title>
                  <sal>4000만원 이상</sal>
                  <region>경기 성남시</region>
                  <closeDt></closeDt>
                  <regDt>2026-07-15</regDt>
                  <wantedInfoUrl>https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=87654321</wantedInfoUrl>
                  <empTpNm>계약직</empTpNm>
                  <career>신입</career>
                </wanted>
              </wantedRoot>
            </result>
            """;

    @Test
    void parseXml_mapsAllFieldsForEachWantedElement() {
        List<WorknetJobItem> items = WorknetJobAdapter.parseXml(SAMPLE_XML);

        assertThat(items).hasSize(2);

        WorknetJobItem first = items.get(0);
        assertThat(first.externalId()).isEqualTo("12345678");
        assertThat(first.companyName()).isEqualTo("가디언즈시큐리티");
        assertThat(first.title()).isEqualTo("정보보안 담당자 채용");
        assertThat(first.salary()).isEqualTo("회사내규에 따름");
        assertThat(first.location()).isEqualTo("서울 강남구");
        assertThat(first.deadline()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(first.sourceUrl()).isEqualTo("https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=12345678");
        assertThat(first.employmentType()).isEqualTo("정규직");
        assertThat(first.careerLevel()).isEqualTo("경력무관");
    }

    @Test
    void parseXml_blankCloseDtMeansNoDeadline() {
        List<WorknetJobItem> items = WorknetJobAdapter.parseXml(SAMPLE_XML);

        WorknetJobItem second = items.get(1);
        assertThat(second.externalId()).isEqualTo("87654321");
        assertThat(second.deadline()).isNull();
    }

    @Test
    void parseXml_emptyResultReturnsEmptyList() {
        List<WorknetJobItem> items = WorknetJobAdapter.parseXml("<result><wantedRoot><total>0</total></wantedRoot></result>");

        assertThat(items).isEmpty();
    }
}
