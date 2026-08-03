package com.guardians.infrastructure.scheduler;

import com.guardians.application.job.JobFacade;
import com.guardians.config.WorknetProperties;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.job.port.WorknetJobPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobImportScheduler {

    private final WorknetJobPort worknetJobPort;
    private final JobFacade jobFacade;
    private final WorknetProperties worknetProperties;

    // 매일 새벽 6시. 한 키워드 호출이 실패해도 나머지 키워드는 계속 진행한다 (PodExpiryReaper와 동일한 원칙).
    @Scheduled(cron = "0 0 6 * * *")
    public void importJobs() {
        for (String keyword : worknetProperties.getImportConfig().getKeywords()) {
            importForKeyword(keyword);
        }
    }

    private void importForKeyword(String keyword) {
        List<WorknetJobItem> items;
        try {
            items = worknetJobPort.searchJobs(keyword);
        } catch (Exception e) {
            log.error("워크넷 채용공고 조회 실패: keyword={}", keyword, e);
            return;
        }

        int imported = 0;
        for (WorknetJobItem item : items) {
            try {
                jobFacade.importExternalJob(item);
                imported++;
            } catch (Exception e) {
                // 공고 하나가 실패해도(DB 제약 위반 등) 같은 키워드의 나머지 공고는 계속 저장한다.
                log.error("채용공고 저장 실패: externalId={}", item.externalId(), e);
            }
        }
        log.info("워크넷 채용공고 수집 완료: keyword={}, count={}", keyword, imported);
    }
}
