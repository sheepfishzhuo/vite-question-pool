package com.questionpool.controller;

import com.questionpool.common.Result;
import com.questionpool.service.StudyReportService;
import com.questionpool.util.JwtUtil;
import com.questionpool.vo.StudyReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/study-report")
@CrossOrigin
public class StudyReportController {
    
    @Autowired
    private StudyReportService studyReportService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping
    public Result<StudyReportVO> getStudyReport(
            HttpServletRequest request,
            @RequestParam(defaultValue = "week") String range) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("请先登录");
        }
        StudyReportVO report = studyReportService.getStudyReport(userId, range);
        return Result.success(report);
    }
    
    @GetMapping("/time-distribution")
    public Result<List<Map<String, Object>>> getTimeDistribution(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("请先登录");
        }
        List<Map<String, Object>> distribution = studyReportService.getTimeDistribution(userId);
        return Result.success(distribution);
    }
}
