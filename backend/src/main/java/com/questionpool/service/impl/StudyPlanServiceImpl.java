package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.StudyPlan;
import com.questionpool.entity.StudyPlanItem;
import com.questionpool.mapper.StudyPlanMapper;
import com.questionpool.mapper.StudyPlanItemMapper;
import com.questionpool.service.StudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudyPlanServiceImpl extends ServiceImpl<StudyPlanMapper, StudyPlan> implements StudyPlanService {
    
    @Autowired
    private StudyPlanItemMapper studyPlanItemMapper;
    
    @Override
    public Page<StudyPlan> getUserPlans(Long userId, Integer current, Integer size, Integer status) {
        Page<StudyPlan> page = new Page<>(current, size);
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getUserId, userId);
        
        if (status != null) {
            wrapper.eq(StudyPlan::getStatus, status);
        }
        
        wrapper.orderByDesc(StudyPlan::getCreateTime);
        
        Page<StudyPlan> result = this.page(page, wrapper);
        
        result.getRecords().forEach(plan -> {
            if (plan.getTargetQuestions() != null && plan.getTargetQuestions() > 0) {
                double progress = (plan.getCompletedQuestions() != null ? plan.getCompletedQuestions() : 0) * 100.0 / plan.getTargetQuestions();
                plan.setProgress(Math.min(100.0, Math.round(progress * 10) / 10.0));
            } else {
                plan.setProgress(0.0);
            }
        });
        
        return result;
    }
    
    @Override
    public StudyPlan getPlanDetail(Long id, Long userId) {
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getId, id).eq(StudyPlan::getUserId, userId);
        StudyPlan plan = this.getOne(wrapper);
        
        if (plan != null) {
            List<StudyPlanItem> items = studyPlanItemMapper.selectByPlanId(plan.getId());
            items.forEach(item -> {
                if (item.getTargetCount() != null && item.getTargetCount() > 0) {
                    double progress = (item.getCompletedCount() != null ? item.getCompletedCount() : 0) * 100.0 / item.getTargetCount();
                    item.setProgress(Math.min(100.0, Math.round(progress * 10) / 10.0));
                } else {
                    item.setProgress(0.0);
                }
            });
            plan.setItems(items);
            plan.setCompletedQuestions(items.stream().mapToInt(i -> i.getCompletedCount() != null ? i.getCompletedCount() : 0).sum());
            
            if (plan.getTargetQuestions() != null && plan.getTargetQuestions() > 0) {
                double progress = (plan.getCompletedQuestions() != null ? plan.getCompletedQuestions() : 0) * 100.0 / plan.getTargetQuestions();
                plan.setProgress(Math.min(100.0, Math.round(progress * 10) / 10.0));
            } else {
                plan.setProgress(0.0);
            }
        }
        
        return plan;
    }
    
    @Override
    @Transactional
    public StudyPlan createPlan(StudyPlan plan, List<Map<String, Object>> items) {
        plan.setCompletedQuestions(0);
        plan.setStatus(0);
        this.save(plan);
        
        if (items != null && !items.isEmpty()) {
            int totalQuestions = 0;
            for (Map<String, Object> item : items) {
                StudyPlanItem planItem = new StudyPlanItem();
                planItem.setPlanId(plan.getId());
                planItem.setCategoryId(Long.valueOf(item.get("categoryId").toString()));
                planItem.setCategoryName(item.get("categoryName").toString());
                planItem.setTargetCount(Integer.valueOf(item.get("targetCount").toString()));
                planItem.setCompletedCount(0);
                
                if (item.get("dueDate") != null) {
                    planItem.setDueDate(LocalDate.parse(item.get("dueDate").toString()));
                }
                
                planItem.setStatus(0);
                studyPlanItemMapper.insert(planItem);
                totalQuestions += planItem.getTargetCount();
            }
            plan.setTargetQuestions(totalQuestions);
            this.updateById(plan);
        }
        
        return plan;
    }
    
    @Override
    @Transactional
    public StudyPlan updatePlan(StudyPlan plan, List<Map<String, Object>> items) {
        StudyPlan existingPlan = this.getById(plan.getId());
        if (existingPlan == null) {
            return null;
        }
        
        existingPlan.setTitle(plan.getTitle());
        existingPlan.setDescription(plan.getDescription());
        existingPlan.setStartDate(plan.getStartDate());
        existingPlan.setEndDate(plan.getEndDate());
        existingPlan.setReminder(plan.getReminder());
        
        if (items != null && !items.isEmpty()) {
            LambdaQueryWrapper<StudyPlanItem> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(StudyPlanItem::getPlanId, plan.getId());
            studyPlanItemMapper.delete(deleteWrapper);
            
            int totalQuestions = 0;
            for (Map<String, Object> item : items) {
                StudyPlanItem planItem = new StudyPlanItem();
                planItem.setPlanId(plan.getId());
                planItem.setCategoryId(Long.valueOf(item.get("categoryId").toString()));
                planItem.setCategoryName(item.get("categoryName").toString());
                planItem.setTargetCount(Integer.valueOf(item.get("targetCount").toString()));
                planItem.setCompletedCount(0);
                
                if (item.get("dueDate") != null) {
                    planItem.setDueDate(LocalDate.parse(item.get("dueDate").toString()));
                }
                
                planItem.setStatus(0);
                studyPlanItemMapper.insert(planItem);
                totalQuestions += planItem.getTargetCount();
            }
            existingPlan.setTargetQuestions(totalQuestions);
        }
        
        this.updateById(existingPlan);
        return existingPlan;
    }
    
    @Override
    @Transactional
    public void updateProgress(Long planId, Integer questionsCompleted) {
        StudyPlan plan = this.getById(planId);
        if (plan != null) {
            int current = plan.getCompletedQuestions() != null ? plan.getCompletedQuestions() : 0;
            plan.setCompletedQuestions(current + questionsCompleted);
            
            if (plan.getCompletedQuestions() >= plan.getTargetQuestions()) {
                plan.setStatus(1);
            }
            
            this.updateById(plan);
        }
    }
    
    @Override
    public Map<String, Object> getPlanStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        long totalPlans = this.count(new LambdaQueryWrapper<StudyPlan>().eq(StudyPlan::getUserId, userId));
        long activePlans = this.count(new LambdaQueryWrapper<StudyPlan>().eq(StudyPlan::getUserId, userId).eq(StudyPlan::getStatus, 0));
        long completedPlans = this.count(new LambdaQueryWrapper<StudyPlan>().eq(StudyPlan::getUserId, userId).eq(StudyPlan::getStatus, 1));
        
        stats.put("totalPlans", totalPlans);
        stats.put("activePlans", activePlans);
        stats.put("completedPlans", completedPlans);
        
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getUserId, userId).eq(StudyPlan::getStatus, 0);
        List<StudyPlan> activePlanList = this.list(wrapper);
        
        int totalTarget = 0;
        int totalCompleted = 0;
        for (StudyPlan plan : activePlanList) {
            totalTarget += plan.getTargetQuestions() != null ? plan.getTargetQuestions() : 0;
            totalCompleted += plan.getCompletedQuestions() != null ? plan.getCompletedQuestions() : 0;
        }
        
        stats.put("totalTargetQuestions", totalTarget);
        stats.put("totalCompletedQuestions", totalCompleted);
        
        if (totalTarget > 0) {
            double overallProgress = Math.round((double) totalCompleted / totalTarget * 100 * 10) / 10.0;
            stats.put("overallProgress", overallProgress);
        } else {
            stats.put("overallProgress", 0.0);
        }
        
        return stats;
    }
    
    @Override
    public List<StudyPlan> getTodayPlans(Long userId) {
        LocalDate today = LocalDate.now();
        
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getUserId, userId)
               .eq(StudyPlan::getStatus, 0)
               .le(StudyPlan::getStartDate, today)
               .ge(StudyPlan::getEndDate, today)
               .orderByAsc(StudyPlan::getEndDate);
        
        List<StudyPlan> plans = this.list(wrapper);
        
        plans.forEach(plan -> {
            if (plan.getTargetQuestions() != null && plan.getTargetQuestions() > 0) {
                double progress = (plan.getCompletedQuestions() != null ? plan.getCompletedQuestions() : 0) * 100.0 / plan.getTargetQuestions();
                plan.setProgress(Math.min(100.0, Math.round(progress * 10) / 10.0));
            } else {
                plan.setProgress(0.0);
            }
        });
        
        return plans;
    }
    
    @Override
    @Transactional
    public void updateProgressByCategory(Long userId, Long categoryId, Integer count) {
        LocalDate today = LocalDate.now();
        
        LambdaQueryWrapper<StudyPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(StudyPlan::getUserId, userId)
                   .eq(StudyPlan::getStatus, 0)
                   .le(StudyPlan::getStartDate, today)
                   .ge(StudyPlan::getEndDate, today);
        
        List<StudyPlan> activePlans = this.list(planWrapper);
        
        for (StudyPlan plan : activePlans) {
            LambdaQueryWrapper<StudyPlanItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(StudyPlanItem::getPlanId, plan.getId())
                       .eq(StudyPlanItem::getCategoryId, categoryId);
            
            StudyPlanItem item = studyPlanItemMapper.selectOne(itemWrapper);
            
            if (item != null) {
                int currentCompleted = item.getCompletedCount() != null ? item.getCompletedCount() : 0;
                item.setCompletedCount(currentCompleted + count);
                
                if (item.getTargetCount() != null && item.getCompletedCount() >= item.getTargetCount()) {
                    item.setStatus(1);
                }
                
                studyPlanItemMapper.updateById(item);
                
                int planCompleted = plan.getCompletedQuestions() != null ? plan.getCompletedQuestions() : 0;
                plan.setCompletedQuestions(planCompleted + count);
                
                if (plan.getTargetQuestions() != null && plan.getCompletedQuestions() >= plan.getTargetQuestions()) {
                    plan.setStatus(1);
                }
                
                this.updateById(plan);
            }
        }
    }
}
