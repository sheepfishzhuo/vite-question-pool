package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.Question;
import com.questionpool.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/question")
@CrossOrigin
public class QuestionController {
    
    @Autowired
    private QuestionService questionService;
    
    @GetMapping("/page")
    public Result<Page<Question>> getQuestionPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(required = false) String examType,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder) {
        Page<Question> page = questionService.getQuestionPage(current, size, keyword, categoryId, type, difficulty, examType, year, sortField, sortOrder);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    public Result<Question> getQuestionById(@PathVariable Long id) {
        Question question = questionService.getById(id);
        return Result.success(question);
    }
    
    @PostMapping
    public Result<String> addQuestion(@RequestBody Question question) {
        questionService.save(question);
        return Result.success("添加成功");
    }
    
    @PutMapping
    public Result<String> updateQuestion(@RequestBody Question question) {
        questionService.updateById(question);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> deleteQuestion(@PathVariable Long id) {
        questionService.removeById(id);
        return Result.success("删除成功");
    }
    
    @GetMapping("/stats")
    public Result<Map<String, Object>> getQuestionStats() {
        Map<String, Object> stats = questionService.getQuestionStats();
        return Result.success(stats);
    }
    
    @PostMapping("/batch-delete")
    public Result<String> batchDeleteQuestions(@RequestBody java.util.List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要删除的题目");
        }
        questionService.removeByIds(ids);
        return Result.success("批量删除成功，共删除 " + ids.size() + " 道题目");
    }
    
    @PostMapping("/batch-category")
    public Result<String> batchUpdateCategory(@RequestBody Map<String, Object> params) {
        java.util.List<Long> ids = (java.util.List<Long>) params.get("ids");
        Long categoryId = Long.valueOf(params.get("categoryId").toString());
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要修改的题目");
        }
        
        questionService.batchUpdateCategory(ids, categoryId);
        return Result.success("批量修改分类成功，共修改 " + ids.size() + " 道题目");
    }
    
    @PostMapping("/batch-difficulty")
    public Result<String> batchUpdateDifficulty(@RequestBody Map<String, Object> params) {
        java.util.List<Long> ids = (java.util.List<Long>) params.get("ids");
        Integer difficulty = Integer.valueOf(params.get("difficulty").toString());
        
        if (ids == null || ids.isEmpty()) {
            return Result.error("请选择要修改的题目");
        }
        
        questionService.batchUpdateDifficulty(ids, difficulty);
        return Result.success("批量修改难度成功，共修改 " + ids.size() + " 道题目");
    }
}
