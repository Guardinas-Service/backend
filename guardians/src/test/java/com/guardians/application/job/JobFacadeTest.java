package com.guardians.application.job;

import com.guardians.domain.job.entity.Job;
import com.guardians.domain.job.port.JobPort;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.user.port.UserPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobFacadeTest {

    @Mock
    private JobPort jobPort;

    @Mock
    private UserPort userPort;

    private JobFacade jobFacade;

    private WorknetJobItem sampleItem(String externalId) {
        return new WorknetJobItem(
                externalId,
                "가디언즈시큐리티",
                "정보보안 담당자",
                "서울",
                "회사내규에 따름",
                "정규직",
                "경력무관",
                LocalDate.now().plusDays(30),
                "https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=" + externalId
        );
    }

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        jobFacade = new JobFacade(jobPort, userPort);
    }

    @Test
    void importExternalJob_savesWhenExternalIdNotSeenBefore() {
        WorknetJobItem item = sampleItem("ext-1");
        when(jobPort.existsByExternalId("ext-1")).thenReturn(false);

        jobFacade.importExternalJob(item);

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);
        verify(jobPort).save(captor.capture());
        Job saved = captor.getValue();
        assertThat(saved.getExternalId()).isEqualTo("ext-1");
        assertThat(saved.getCompanyName()).isEqualTo("가디언즈시큐리티");
        assertThat(saved.getIsActive()).isTrue();
    }

    @Test
    void importExternalJob_skipsWhenExternalIdAlreadySeen() {
        WorknetJobItem item = sampleItem("ext-2");
        when(jobPort.existsByExternalId("ext-2")).thenReturn(true);

        jobFacade.importExternalJob(item);

        verify(jobPort, never()).save(any());
    }
}
