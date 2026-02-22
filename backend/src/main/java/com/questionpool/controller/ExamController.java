package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.UserPaper;
import com.questionpool.service.UserPaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/exam")
@CrossOrigin
public class ExamController {
    
    @Autowired
    private UserPaperService userPaperService;
    
    @PostMapping("/start/{paperId}")
    public Result<UserPaper> startExam(@PathVariable Long paperId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            userId = 1L;
        }
        
        UserPaper userPaper = userPaperService.startExam(userId, paperId);
        if (userPaper == null) {
            return Result.error("试卷不存在");
        }
        return Result.success(userPaper);
    }
    
    @PostMapping("/submit")
    public Result<UserPaper> submitExam(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            userId = 1L;
        }
        
        Long paperId = Long.valueOf(params.get("paperId").toString());
        
        @SuppressWarnings("unchecked")
        Map<String, String> answers = (Map<String, String>) params.get("answers");
        
        UserPaper userPaper = userPaperService.submitExam(userId, paperId, 
            answers != null ? convertAnswers(answers) : Map.of());
        
        if (userPaper == null) {
            return Result.error("提交失败，未找到考试记录");
        }
        return Result.success("提交成功", userPaper);
    }
    
    private Map<Long, String> convertAnswers(Map<String, String> answers) {
        Map<Long, String> result = new java.util.HashMap<>();
        answers.forEach((k, v) -> result.put(Long.valueOf(k), v));
        return result;
    }
    
    @GetMapping("/history")
    public Result<Page<UserPaper>> getExamHistory(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            userId = 1L;
        }
        
        Page<UserPaper> page = userPaperService.getUserExamHistory(userId, current, size);
        return Result.success(page);
    }
    
    @GetMapping("/result/{id}")
    public Result<UserPaper> getExamResult(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            userId = 1L;
        }
        
        UserPaper userPaper = userPaperService.getExamResult(id, userId);
        if (userPaper == null) {
            return Result.error("考试记录不存在");
        }
        return Result.success(userPaper);
    }
}
