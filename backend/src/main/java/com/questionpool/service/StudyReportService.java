package com.questionpool.service;

import com.questionpool.vo.StudyReportVO;
import java.util.List;
import java.util.Map;

public interface StudyReportService {
    StudyReportVO getStudyReport(Long userId, String range);
    List<Map<String, Object>> getTimeDistribution(Long userId);
}
