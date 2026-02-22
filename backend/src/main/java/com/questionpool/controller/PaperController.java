package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.Paper;
import com.questionpool.entity.PaperQuestion;
import com.questionpool.service.PaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/paper")
@CrossOrigin
public class PaperController {
    
    @Autowired
    private PaperService paperService;
    
    @GetMapping("/list")
    public Result<List<Paper>> getPaperList() {
        List<Paper> papers = paperService.list();
        return Result.success(papers);
    }
    
    @GetMapping("/page")
    public Result<Page<Paper>> getPaperPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String examType) {
        Page<Paper> page = paperService.getPaperPage(current, size, keyword, examType);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    public Result<Paper> getPaperDetail(@PathVariable Long id) {
        Paper paper = paperService.getPaperDetail(id);
        if (paper == null) {
            return Result.error("试卷不存在");
        }
        return Result.success(paper);
    }
    
    @GetMapping("/{id}/questions")
    public Result<List<PaperQuestion>> getPaperQuestions(@PathVariable Long id) {
        List<PaperQuestion> questions = paperService.getPaperQuestions(id);
        return Result.success(questions);
    }
    
    @PostMapping
    public Result<String> createPaper(@RequestBody Map<String, Object> params) {
        Paper paper = new Paper();
        paper.setTitle((String) params.get("title"));
        paper.setDescription((String) params.get("description"));
        paper.setDuration((Integer) params.get("duration"));
        paper.setExamType((String) params.get("examType"));
        paper.setCreateUserId(1L);
        
        @SuppressWarnings("unchecked")
        List<Object> rawIds = (List<Object>) params.get("questionIds");
        
        if (rawIds == null || rawIds.isEmpty()) {
            return Result.error("请选择题目");
        }
        
        List<Long> questionIds = rawIds.stream()
            .map(id -> Long.valueOf(id.toString()))
            .collect(Collectors.toList());
        
        paperService.createPaper(paper, questionIds);
        return Result.success("创建成功");
    }
    
    @PutMapping
    public Result<String> updatePaper(@RequestBody Map<String, Object> params) {
        Paper paper = new Paper();
        paper.setId(Long.valueOf(params.get("id").toString()));
        paper.setTitle((String) params.get("title"));
        paper.setDescription((String) params.get("description"));
        paper.setDuration((Integer) params.get("duration"));
        paper.setExamType((String) params.get("examType"));
        
        @SuppressWarnings("unchecked")
        List<Object> rawIds = (List<Object>) params.get("questionIds");
        
        if (rawIds == null || rawIds.isEmpty()) {
            return Result.error("请选择题目");
        }
        
        List<Long> questionIds = rawIds.stream()
            .map(id -> Long.valueOf(id.toString()))
            .collect(Collectors.toList());
        
        paperService.updatePaper(paper, questionIds);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> deletePaper(@PathVariable Long id) {
        paperService.removeById(id);
        return Result.success("删除成功");
    }
    
    @PostMapping("/generate")
    public Result<Map<String, Object>> generatePaper(@RequestBody Map<String, Object> params) {
        Paper paper = new Paper();
        paper.setTitle((String) params.get("title"));
        paper.setDescription((String) params.get("description"));
        paper.setDuration((Integer) params.get("duration"));
        paper.setExamType((String) params.get("examType"));
        paper.setCreateUserId(1L);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> conditions = (Map<String, Object>) params.get("conditions");
        
        if (conditions == null || conditions.isEmpty()) {
            return Result.error("请设置组卷条件");
        }
        
        Long paperId = paperService.generatePaper(paper, conditions);
        if (paperId == null) {
            return Result.error("没有找到符合条件的题目，请调整组卷条件");
        }
        
        return Result.success("组卷成功", Map.of("id", paperId));
    }
}
