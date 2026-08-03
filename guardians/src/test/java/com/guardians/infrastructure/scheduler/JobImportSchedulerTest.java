package com.guardians.infrastructure.scheduler;

import com.guardians.application.job.JobFacade;
import com.guardians.config.WorknetProperties;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.job.port.WorknetJobPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobImportSchedulerTest {

    @Mock
    private WorknetJobPort worknetJobPort;

    @Mock
    private JobFacade jobFacade;

    private WorknetProperties worknetProperties;
    private JobImportScheduler scheduler;

    private WorknetJobItem item(String externalId) {
        return new WorknetJobItem(externalId, "회사", "제목", "지역", "급여", "정규직", "경력무관",
                LocalDate.now().plusDays(30), "https://example.com/" + externalId);
    }

    @BeforeEach
    void setUp() {
        worknetProperties = new WorknetProperties();
        WorknetProperties.Import importConfig = new WorknetProperties.Import();
        importConfig.setKeywords(List.of("정보보안", "백엔드개발자"));
        worknetProperties.setImportConfig(importConfig);

        scheduler = new JobImportScheduler(worknetJobPort, jobFacade, worknetProperties);
    }

    @Test
    void importJobs_continuesToNextKeywordWhenOneKeywordFails() {
        when(worknetJobPort.searchJobs("정보보안")).thenThrow(new RuntimeException("워크넷 API 오류"));
        when(worknetJobPort.searchJobs("백엔드개발자")).thenReturn(List.of(item("ext-1"), item("ext-2")));

        scheduler.importJobs();

        verify(jobFacade).importExternalJob(item("ext-1"));
        verify(jobFacade).importExternalJob(item("ext-2"));
    }

    @Test
    void importJobs_callsImportExternalJobForEveryItemAcrossAllKeywords() {
        when(worknetJobPort.searchJobs("정보보안")).thenReturn(List.of(item("ext-3")));
        when(worknetJobPort.searchJobs("백엔드개발자")).thenReturn(List.of(item("ext-4")));

        scheduler.importJobs();

        verify(jobFacade, times(1)).importExternalJob(item("ext-3"));
        verify(jobFacade, times(1)).importExternalJob(item("ext-4"));
    }
}
