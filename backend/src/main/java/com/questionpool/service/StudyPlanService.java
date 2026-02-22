package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.StudyPlan;
import java.util.List;
import java.util.Map;

public interface StudyPlanService extends IService<StudyPlan> {
    Page<StudyPlan> getUserPlans(Long userId, Integer current, Integer size, Integer status);
    StudyPlan getPlanDetail(Long id, Long userId);
    StudyPlan createPlan(StudyPlan plan, List<Map<String, Object>> items);
    StudyPlan updatePlan(StudyPlan plan, List<Map<String, Object>> items);
    void updateProgress(Long planId, Integer questionsCompleted);
    void updateProgressByCategory(Long userId, Long categoryId, Integer count);
    Map<String, Object> getPlanStats(Long userId);
    List<StudyPlan> getTodayPlans(Long userId);
}
