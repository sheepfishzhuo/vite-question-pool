package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.StudyPlan;
import com.questionpool.service.StudyPlanService;
import com.questionpool.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/study-plan")
@CrossOrigin
public class StudyPlanController {
    
    @Autowired
    private StudyPlanService studyPlanService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/list")
    public Result<Page<StudyPlan>> getUserPlans(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Page<StudyPlan> page = studyPlanService.getUserPlans(userId, current, size, status);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    public Result<StudyPlan> getPlanDetail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        StudyPlan plan = studyPlanService.getPlanDetail(id, userId);
        if (plan == null) {
            return Result.error("计划不存在");
        }
        return Result.success(plan);
    }
    
    @PostMapping
    public Result<StudyPlan> createPlan(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        
        StudyPlan plan = new StudyPlan();
        plan.setUserId(userId);
        plan.setTitle((String) params.get("title"));
        plan.setDescription((String) params.get("description"));
        if (params.get("startDate") != null) {
            plan.setStartDate(java.time.LocalDate.parse((String) params.get("startDate")));
        }
        if (params.get("endDate") != null) {
            plan.setEndDate(java.time.LocalDate.parse((String) params.get("endDate")));
        }
        plan.setReminder(params.get("reminder") != null ? Integer.valueOf(params.get("reminder").toString()) : 0);
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
        
        StudyPlan created = studyPlanService.createPlan(plan, items);
        return Result.success("创建成功", created);
    }
    
    @PutMapping("/{id}")
    public Result<StudyPlan> updatePlan(@PathVariable Long id, @RequestBody Map<String, Object> params, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        
        StudyPlan plan = new StudyPlan();
        plan.setId(id);
        plan.setUserId(userId);
        plan.setTitle((String) params.get("title"));
        plan.setDescription((String) params.get("description"));
        if (params.get("startDate") != null) {
            plan.setStartDate(java.time.LocalDate.parse((String) params.get("startDate")));
        }
        if (params.get("endDate") != null) {
            plan.setEndDate(java.time.LocalDate.parse((String) params.get("endDate")));
        }
        plan.setReminder(params.get("reminder") != null ? Integer.valueOf(params.get("reminder").toString()) : 0);
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
        
        StudyPlan updated = studyPlanService.updatePlan(plan, items);
        if (updated == null) {
            return Result.error("计划不存在");
        }
        return Result.success("更新成功", updated);
    }
    
    @DeleteMapping("/{id}")
    public Result<String> deletePlan(@PathVariable Long id, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        
        StudyPlan plan = studyPlanService.getById(id);
        if (plan == null || !plan.getUserId().equals(userId)) {
            return Result.error("计划不存在");
        }
        
        studyPlanService.removeById(id);
        return Result.success("删除成功");
    }
    
    @PostMapping("/{id}/progress")
    public Result<String> updateProgress(@PathVariable Long id, @RequestParam Integer count, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        
        StudyPlan plan = studyPlanService.getById(id);
        if (plan == null || !plan.getUserId().equals(userId)) {
            return Result.error("计划不存在");
        }
        
        studyPlanService.updateProgress(id, count);
        return Result.success("更新成功");
    }
    
    @PostMapping("/progress/category")
    public Result<String> updateProgressByCategory(@RequestParam Long categoryId, @RequestParam Integer count, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        if (userId == null) {
            return Result.error("请先登录");
        }
        studyPlanService.updateProgressByCategory(userId, categoryId, count);
        return Result.success("更新成功");
    }
    
    @GetMapping("/stats")
    public Result<Map<String, Object>> getPlanStats(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        Map<String, Object> stats = studyPlanService.getPlanStats(userId);
        return Result.success(stats);
    }
    
    @GetMapping("/today")
    public Result<List<StudyPlan>> getTodayPlans(HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        List<StudyPlan> plans = studyPlanService.getTodayPlans(userId);
        return Result.success(plans);
    }
}
