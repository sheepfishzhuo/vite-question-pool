package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.Paper;
import com.questionpool.entity.PaperQuestion;
import com.questionpool.entity.Question;
import com.questionpool.mapper.PaperMapper;
import com.questionpool.mapper.PaperQuestionMapper;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.service.PaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PaperServiceImpl extends ServiceImpl<PaperMapper, Paper> implements PaperService {
    
    @Autowired
    private PaperMapper paperMapper;
    
    @Autowired
    private PaperQuestionMapper paperQuestionMapper;
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Override
    public Page<Paper> getPaperPage(Integer current, Integer size, String keyword, String examType) {
        Page<Paper> page = new Page<>(current, size);
        LambdaQueryWrapper<Paper> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Paper::getTitle, keyword);
        }
        
        if (StringUtils.hasText(examType)) {
            wrapper.eq(Paper::getExamType, examType);
        }
        
        wrapper.orderByDesc(Paper::getCreateTime);
        
        Page<Paper> result = this.page(page, wrapper);
        result.getRecords().forEach(paper -> {
            paper.setCreateUserName(getCreatorName(paper.getCreateUserId()));
        });
        
        return result;
    }
    
    private String getCreatorName(Long userId) {
        return "管理员";
    }
    
    @Override
    public Paper getPaperDetail(Long id) {
        Paper paper = this.getById(id);
        if (paper != null) {
            paper.setCreateUserName(getCreatorName(paper.getCreateUserId()));
        }
        return paper;
    }
    
    @Override
    @Transactional
    public Long createPaper(Paper paper, List<Long> questionIds) {
        paper.setQuestionCount(questionIds.size());
        
        int totalScore = 0;
        int sort = 1;
        for (Long questionId : questionIds) {
            PaperQuestion pq = new PaperQuestion();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(questionId);
            int score = calculateScore(questionId);
            pq.setScore(score);
            pq.setSort(sort++);
            totalScore += score;
            paperQuestionMapper.insert(pq);
        }
        
        paper.setTotalScore(totalScore);
        this.save(paper);
        
        return paper.getId();
    }
    
    private Integer calculateScore(Long questionId) {
        Question question = questionMapper.selectById(questionId);
        if (question == null) return 2;
        
        return switch (question.getType()) {
            case "single_choice" -> 2;
            case "multi_choice" -> 3;
            case "true_false" -> 1;
            case "fill_blank" -> 3;
            case "essay" -> 10;
            default -> 2;
        };
    }
    
    @Override
    @Transactional
    public void updatePaper(Paper paper, List<Long> questionIds) {
        paper.setQuestionCount(questionIds.size());
        
        LambdaQueryWrapper<PaperQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PaperQuestion::getPaperId, paper.getId());
        paperQuestionMapper.delete(wrapper);
        
        int totalScore = 0;
        int sort = 1;
        for (Long questionId : questionIds) {
            PaperQuestion pq = new PaperQuestion();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(questionId);
            int score = calculateScore(questionId);
            pq.setScore(score);
            pq.setSort(sort++);
            totalScore += score;
            paperQuestionMapper.insert(pq);
        }
        
        paper.setTotalScore(totalScore);
        this.updateById(paper);
    }
    
    @Override
    public List<PaperQuestion> getPaperQuestions(Long paperId) {
        return paperQuestionMapper.selectByPaperId(paperId);
    }
    
    @Override
    @Transactional
    public Long generatePaper(Paper paper, Map<String, Object> conditions) {
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        
        if (conditions.containsKey("categoryId")) {
            wrapper.eq(Question::getCategoryId, Long.valueOf(conditions.get("categoryId").toString()));
        }
        
        if (conditions.containsKey("examType") && StringUtils.hasText(conditions.get("examType").toString())) {
            wrapper.eq(Question::getExamType, conditions.get("examType").toString());
        }
        
        if (conditions.containsKey("difficulty")) {
            wrapper.eq(Question::getDifficulty, Integer.valueOf(conditions.get("difficulty").toString()));
        }
        
        if (conditions.containsKey("year")) {
            wrapper.eq(Question::getYear, Integer.valueOf(conditions.get("year").toString()));
        }
        
        Map<String, Integer> typeCountMap = new HashMap<>();
        if (conditions.containsKey("typeConfig")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> typeConfig = (Map<String, Object>) conditions.get("typeConfig");
            typeConfig.forEach((type, count) -> {
                typeCountMap.put(type, Integer.valueOf(count.toString()));
            });
        }
        
        List<Question> selectedQuestions = new ArrayList<>();
        
        if (!typeCountMap.isEmpty()) {
            for (Map.Entry<String, Integer> entry : typeCountMap.entrySet()) {
                LambdaQueryWrapper<Question> typeWrapper = wrapper.clone();
                typeWrapper.eq(Question::getType, entry.getKey());
                typeWrapper.last("ORDER BY RAND() LIMIT " + entry.getValue());
                List<Question> typeQuestions = questionMapper.selectList(typeWrapper);
                selectedQuestions.addAll(typeQuestions);
            }
        } else {
            int totalCount = conditions.containsKey("totalCount") 
                ? Integer.valueOf(conditions.get("totalCount").toString()) 
                : 50;
            
            if (conditions.containsKey("types")) {
                @SuppressWarnings("unchecked")
                List<String> types = (List<String>) conditions.get("types");
                wrapper.in(Question::getType, types);
            }
            
            wrapper.last("ORDER BY RAND() LIMIT " + totalCount);
            selectedQuestions = questionMapper.selectList(wrapper);
        }
        
        if (selectedQuestions.isEmpty()) {
            return null;
        }
        
        List<Long> questionIds = selectedQuestions.stream()
            .map(Question::getId)
            .collect(Collectors.toList());
        
        paper.setQuestionCount(questionIds.size());
        this.save(paper);
        
        int totalScore = 0;
        int sort = 1;
        for (Question question : selectedQuestions) {
            PaperQuestion pq = new PaperQuestion();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(question.getId());
            int score = calculateScoreByType(question.getType());
            pq.setScore(score);
            pq.setSort(sort++);
            totalScore += score;
            paperQuestionMapper.insert(pq);
        }
        
        paper.setTotalScore(totalScore);
        this.updateById(paper);
        
        return paper.getId();
    }
    
    private Integer calculateScoreByType(String type) {
        return switch (type) {
            case "single_choice" -> 2;
            case "multi_choice" -> 3;
            case "true_false" -> 1;
            case "fill_blank" -> 3;
            case "essay" -> 10;
            default -> 2;
        };
    }
}
