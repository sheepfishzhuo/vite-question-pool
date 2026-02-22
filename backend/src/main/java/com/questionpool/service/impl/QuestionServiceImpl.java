package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.Question;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.service.QuestionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {
    
    @Override
    public Page<Question> getQuestionPage(Integer current, Integer size, String keyword, Long categoryId, String type, Integer difficulty, String examType, Integer year, String sortField, String sortOrder) {
        Page<Question> page = new Page<>(current, size);
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Question::getTitle, keyword)
                   .or()
                   .like(Question::getContent, keyword));
        }
        
        if (categoryId != null) {
            wrapper.eq(Question::getCategoryId, categoryId);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Question::getType, type);
        }
        
        if (difficulty != null) {
            wrapper.eq(Question::getDifficulty, difficulty);
        }
        
        if (StringUtils.hasText(examType)) {
            wrapper.eq(Question::getExamType, examType);
        }
        
        if (year != null) {
            wrapper.eq(Question::getYear, year);
        }
        
        if (StringUtils.hasText(sortField) && StringUtils.hasText(sortOrder)) {
            boolean isAsc = "asc".equalsIgnoreCase(sortOrder);
            switch (sortField) {
                case "createTime":
                    wrapper.orderBy(true, isAsc, Question::getCreateTime);
                    break;
                case "difficulty":
                    wrapper.orderBy(true, isAsc, Question::getDifficulty);
                    break;
                case "viewCount":
                    wrapper.orderBy(true, isAsc, Question::getViewCount);
                    break;
                case "correctRate":
                    wrapper.orderBy(true, isAsc, Question::getCorrectRate);
                    break;
                default:
                    wrapper.orderByDesc(Question::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(Question::getCreateTime);
        }
        
        return this.page(page, wrapper);
    }
    
    @Override
    public Map<String, Object> getQuestionStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long total = this.count();
        stats.put("total", total);
        
        long singleChoice = this.count(new LambdaQueryWrapper<Question>().eq(Question::getType, "single_choice"));
        long multiChoice = this.count(new LambdaQueryWrapper<Question>().eq(Question::getType, "multi_choice"));
        long trueFalse = this.count(new LambdaQueryWrapper<Question>().eq(Question::getType, "true_false"));
        long essay = this.count(new LambdaQueryWrapper<Question>().eq(Question::getType, "essay"));
        long fillBlank = this.count(new LambdaQueryWrapper<Question>().eq(Question::getType, "fill_blank"));
        
        Map<String, Long> typeStats = new HashMap<>();
        typeStats.put("single_choice", singleChoice);
        typeStats.put("multi_choice", multiChoice);
        typeStats.put("true_false", trueFalse);
        typeStats.put("essay", essay);
        typeStats.put("fill_blank", fillBlank);
        stats.put("typeStats", typeStats);
        
        long easy = this.count(new LambdaQueryWrapper<Question>().eq(Question::getDifficulty, 1));
        long medium = this.count(new LambdaQueryWrapper<Question>().eq(Question::getDifficulty, 2));
        long hard = this.count(new LambdaQueryWrapper<Question>().eq(Question::getDifficulty, 3));
        
        Map<String, Long> difficultyStats = new HashMap<>();
        difficultyStats.put("easy", easy);
        difficultyStats.put("medium", medium);
        difficultyStats.put("hard", hard);
        stats.put("difficultyStats", difficultyStats);
        
        long national = this.count(new LambdaQueryWrapper<Question>().eq(Question::getExamType, "national"));
        long provincial = this.count(new LambdaQueryWrapper<Question>().eq(Question::getExamType, "provincial"));
        long publicExam = this.count(new LambdaQueryWrapper<Question>().eq(Question::getExamType, "public"));
        
        Map<String, Long> examTypeStats = new HashMap<>();
        examTypeStats.put("national", national);
        examTypeStats.put("provincial", provincial);
        examTypeStats.put("public", publicExam);
        stats.put("examTypeStats", examTypeStats);
        
        return stats;
    }
    
    @Override
    public void batchUpdateCategory(List<Long> ids, Long categoryId) {
        LambdaUpdateWrapper<Question> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Question::getId, ids)
                    .set(Question::getCategoryId, categoryId);
        this.update(updateWrapper);
    }
    
    @Override
    public void batchUpdateDifficulty(List<Long> ids, Integer difficulty) {
        LambdaUpdateWrapper<Question> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Question::getId, ids)
                    .set(Question::getDifficulty, difficulty);
        this.update(updateWrapper);
    }
}
