package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.questionpool.entity.Paper;
import com.questionpool.entity.PaperQuestion;
import com.questionpool.entity.Question;
import com.questionpool.entity.UserPaper;
import com.questionpool.mapper.PaperMapper;
import com.questionpool.mapper.PaperQuestionMapper;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.mapper.UserPaperMapper;
import com.questionpool.mapper.UserMapper;
import com.questionpool.service.UserPaperService;
import com.questionpool.service.ErrorBookService;
import com.questionpool.service.StudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserPaperServiceImpl extends ServiceImpl<UserPaperMapper, UserPaper> implements UserPaperService {
    
    @Autowired
    private UserPaperMapper userPaperMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PaperMapper paperMapper;
    
    @Autowired
    private PaperQuestionMapper paperQuestionMapper;
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Autowired
    private ErrorBookService errorBookService;
    
    @Autowired
    private StudyPlanService studyPlanService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    @Transactional
    public UserPaper startExam(Long userId, Long paperId) {
        LambdaQueryWrapper<UserPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPaper::getUserId, userId)
               .eq(UserPaper::getPaperId, paperId)
               .eq(UserPaper::getStatus, 0);
        
        UserPaper existingExam = this.getOne(wrapper);
        if (existingExam != null) {
            existingExam.setPaper(paperMapper.selectById(paperId));
            return existingExam;
        }
        
        UserPaper userPaper = new UserPaper();
        userPaper.setUserId(userId);
        userPaper.setPaperId(paperId);
        userPaper.setStartTime(LocalDateTime.now());
        userPaper.setStatus(0);
        
        Paper paper = paperMapper.selectById(paperId);
        userPaper.setTotalScore(paper.getTotalScore());
        
        this.save(userPaper);
        userPaper.setPaper(paper);
        
        return userPaper;
    }
    
    @Override
    @Transactional
    public UserPaper submitExam(Long userId, Long paperId, Map<Long, String> answers) {
        LambdaQueryWrapper<UserPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPaper::getUserId, userId)
               .eq(UserPaper::getPaperId, paperId)
               .eq(UserPaper::getStatus, 0);
        
        UserPaper userPaper = this.getOne(wrapper);
        if (userPaper == null) {
            return null;
        }
        
        List<PaperQuestion> paperQuestions = paperQuestionMapper.selectByPaperId(paperId);
        
        int totalScore = 0;
        Map<Long, Integer> categoryQuestionCount = new HashMap<>();
        
        for (PaperQuestion pq : paperQuestions) {
            Question question = questionMapper.selectById(pq.getQuestionId());
            String userAnswer = answers.get(pq.getQuestionId());
            
            if (question.getCategoryId() != null) {
                categoryQuestionCount.merge(question.getCategoryId(), 1, Integer::sum);
            }
            
            if (userAnswer != null && checkAnswer(question, userAnswer)) {
                totalScore += pq.getScore();
            } else if (userAnswer != null && !checkAnswer(question, userAnswer)) {
                errorBookService.addToErrorBook(userId, pq.getQuestionId());
            }
        }
        
        userPaper.setScore(totalScore);
        userPaper.setSubmitTime(LocalDateTime.now());
        userPaper.setStatus(1);
        
        if (userPaper.getStartTime() != null) {
            Duration duration = Duration.between(userPaper.getStartTime(), userPaper.getSubmitTime());
            userPaper.setDuration((int) duration.toMinutes());
        }
        
        try {
            userPaper.setUserAnswers(objectMapper.writeValueAsString(answers));
        } catch (Exception e) {
            userPaper.setUserAnswers("{}");
        }
        
        this.updateById(userPaper);
        
        for (Map.Entry<Long, Integer> entry : categoryQuestionCount.entrySet()) {
            studyPlanService.updateProgressByCategory(userId, entry.getKey(), entry.getValue());
        }
        
        userPaper.setPaper(paperMapper.selectById(paperId));
        
        return userPaper;
    }
    
    private boolean checkAnswer(Question question, String userAnswer) {
        String correctAnswer = question.getAnswer();
        if (correctAnswer == null || userAnswer == null) return false;
        
        String ua = userAnswer.trim();
        String ca = correctAnswer.trim();
        
        if ("true_false".equals(question.getType())) {
            return ua.equals(ca);
        }
        
        return ca.equalsIgnoreCase(ua);
    }
    
    @Override
    public Page<UserPaper> getUserExamHistory(Long userId, Integer current, Integer size) {
        Page<UserPaper> page = new Page<>(current, size);
        LambdaQueryWrapper<UserPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPaper::getUserId, userId)
               .eq(UserPaper::getStatus, 1)
               .orderByDesc(UserPaper::getSubmitTime);
        
        Page<UserPaper> result = this.page(page, wrapper);
        result.getRecords().forEach(up -> {
            up.setPaper(paperMapper.selectById(up.getPaperId()));
        });
        
        return result;
    }
    
    @Override
    public UserPaper getExamResult(Long id, Long userId) {
        LambdaQueryWrapper<UserPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPaper::getId, id)
               .eq(UserPaper::getUserId, userId);
        
        UserPaper userPaper = this.getOne(wrapper);
        if (userPaper != null) {
            userPaper.setPaper(paperMapper.selectById(userPaper.getPaperId()));
            
            List<PaperQuestion> questions = paperQuestionMapper.selectByPaperId(userPaper.getPaperId());
            for (PaperQuestion pq : questions) {
                Question question = questionMapper.selectById(pq.getQuestionId());
                pq.setQuestion(question);
            }
            userPaper.setQuestions(questions);
        }
        
        return userPaper;
    }
    
    @Override
    public Page<UserPaper> getAllExamRecords(Integer current, Integer size, String username, String paperTitle, Integer status) {
        Page<UserPaper> page = new Page<>(current, size);
        List<UserPaper> records = userPaperMapper.selectAllWithDetails((current - 1) * size, size, username, paperTitle, status);
        int total = userPaperMapper.countAllWithDetails(username, paperTitle, status);
        
        page.setRecords(records);
        page.setTotal(total);
        
        return page;
    }
    
    @Override
    public UserPaper getExamRecordDetail(Long id) {
        UserPaper userPaper = this.getById(id);
        if (userPaper != null) {
            userPaper.setPaper(paperMapper.selectById(userPaper.getPaperId()));
            
            var user = userMapper.selectById(userPaper.getUserId());
            if (user != null) {
                userPaper.setUsername(user.getUsername());
            }
            
            List<PaperQuestion> questions = paperQuestionMapper.selectByPaperId(userPaper.getPaperId());
            for (PaperQuestion pq : questions) {
                Question question = questionMapper.selectById(pq.getQuestionId());
                pq.setQuestion(question);
            }
            userPaper.setQuestions(questions);
        }
        
        return userPaper;
    }
    
    @Override
    public Map<String, Object> getExamRecordsStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalRecords = this.count();
        long completedRecords = this.count(new LambdaQueryWrapper<UserPaper>().eq(UserPaper::getStatus, 1));
        
        stats.put("totalRecords", totalRecords);
        stats.put("completedRecords", completedRecords);
        
        LambdaQueryWrapper<UserPaper> avgWrapper = new LambdaQueryWrapper<>();
        avgWrapper.eq(UserPaper::getStatus, 1);
        List<UserPaper> completedPapers = this.list(avgWrapper);
        
        if (!completedPapers.isEmpty()) {
            double avgScore = completedPapers.stream()
                .filter(p -> p.getScore() != null)
                .mapToInt(UserPaper::getScore)
                .average()
                .orElse(0);
            stats.put("avgScore", Math.round(avgScore * 10) / 10.0);
            
            double avgDuration = completedPapers.stream()
                .filter(p -> p.getDuration() != null)
                .mapToInt(UserPaper::getDuration)
                .average()
                .orElse(0);
            stats.put("avgDuration", Math.round(avgDuration * 10) / 10.0);
            
            long passCount = completedPapers.stream()
                .filter(p -> p.getScore() != null && p.getTotalScore() != null && p.getScore() >= p.getTotalScore() * 0.6)
                .count();
            stats.put("passRate", Math.round((double) passCount / completedPapers.size() * 100 * 10) / 10.0);
        } else {
            stats.put("avgScore", 0);
            stats.put("avgDuration", 0);
            stats.put("passRate", 0);
        }
        
        return stats;
    }
}
