package com.guardians.domain.job.port;

import java.util.List;

public interface WorknetJobPort {
    List<WorknetJobItem> searchJobs(String keyword);
}
