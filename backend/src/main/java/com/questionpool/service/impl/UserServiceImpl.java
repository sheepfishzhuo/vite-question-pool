package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.Question;
import com.questionpool.entity.User;
import com.questionpool.mapper.CategoryMapper;
import com.questionpool.mapper.ErrorBookMapper;
import com.questionpool.mapper.FavoriteMapper;
import com.questionpool.mapper.PaperMapper;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.mapper.UserAnswerMapper;
import com.questionpool.mapper.UserMapper;
import com.questionpool.mapper.UserPaperMapper;
import com.questionpool.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Autowired
    private UserAnswerMapper userAnswerMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private PaperMapper paperMapper;
    
    @Autowired
    private UserPaperMapper userPaperMapper;
    
    @Autowired
    private ErrorBookMapper errorBookMapper;
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    @Override
    public User login(String username, String password) {
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username)
               .eq(User::getPassword, md5Password);
        return this.getOne(wrapper);
    }
    
    @Override
    public User register(String username, String password, String nickname) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (this.count(wrapper) > 0) {
            return null;
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        user.setNickname(nickname != null ? nickname : username);
        user.setRole("user");
        user.setStatus(1);
        this.save(user);
        return user;
    }
    
    @Override
    public Page<User> getUserPage(Integer current, Integer size, String keyword, String role, Integer status) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                   .or()
                   .like(User::getNickname, keyword));
        }
        
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        
        return this.page(page, wrapper);
    }
    
    @Override
    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalUsers = this.count();
        long activeUsers = this.count(new LambdaQueryWrapper<User>().eq(User::getStatus, 1));
        
        stats.put("userCount", totalUsers);
        stats.put("activeUserCount", activeUsers);
        stats.put("questionCount", questionMapper.selectCount(null));
        stats.put("categoryCount", categoryMapper.selectCount(null));
        stats.put("paperCount", paperMapper.selectCount(null));
        
        long singleChoiceCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getType, "single_choice"));
        long multiChoiceCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getType, "multi_choice"));
        long trueFalseCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getType, "true_false"));
        long essayCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getType, "essay"));
        long fillBlankCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getType, "fill_blank"));
        
        stats.put("singleChoiceCount", singleChoiceCount);
        stats.put("multiChoiceCount", multiChoiceCount);
        stats.put("trueFalseCount", trueFalseCount);
        stats.put("essayCount", essayCount);
        stats.put("fillBlankCount", fillBlankCount);
        
        long easyCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getDifficulty, 1));
        long mediumCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getDifficulty, 2));
        long hardCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getDifficulty, 3));
        
        stats.put("easyCount", easyCount);
        stats.put("mediumCount", mediumCount);
        stats.put("hardCount", hardCount);
        
        long examCount = userPaperMapper.selectCount(null);
        stats.put("examCount", examCount);
        
        return stats;
    }
    
    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        
        String md5OldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!user.getPassword().equals(md5OldPassword)) {
            return false;
        }
        
        user.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        this.updateById(user);
        return true;
    }
    
    @Override
    public Map<String, Object> getUserStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<com.questionpool.entity.UserPaper> paperWrapper = new LambdaQueryWrapper<>();
        paperWrapper.eq(com.questionpool.entity.UserPaper::getUserId, userId)
                   .eq(com.questionpool.entity.UserPaper::getStatus, 1);
        long practiceCount = userPaperMapper.selectCount(paperWrapper);
        
        LambdaQueryWrapper<com.questionpool.entity.Favorite> favWrapper = new LambdaQueryWrapper<>();
        favWrapper.eq(com.questionpool.entity.Favorite::getUserId, userId);
        long favoriteCount = favoriteMapper.selectCount(favWrapper);
        
        LambdaQueryWrapper<com.questionpool.entity.ErrorBook> errWrapper = new LambdaQueryWrapper<>();
        errWrapper.eq(com.questionpool.entity.ErrorBook::getUserId, userId);
        long errorCount = errorBookMapper.selectCount(errWrapper);
        
        double correctRate = 0.0;
        if (practiceCount > 0) {
            int totalCorrect = 0;
            int totalQuestions = 0;
            
            LambdaQueryWrapper<com.questionpool.entity.UserPaper> allPapersWrapper = new LambdaQueryWrapper<>();
            allPapersWrapper.eq(com.questionpool.entity.UserPaper::getUserId, userId)
                           .eq(com.questionpool.entity.UserPaper::getStatus, 1);
            java.util.List<com.questionpool.entity.UserPaper> papers = userPaperMapper.selectList(allPapersWrapper);
            
            for (com.questionpool.entity.UserPaper paper : papers) {
                if (paper.getScore() != null && paper.getTotalScore() != null && paper.getTotalScore() > 0) {
                    totalCorrect += paper.getScore();
                    totalQuestions += paper.getTotalScore();
                }
            }
            
            if (totalQuestions > 0) {
                correctRate = Math.round((double) totalCorrect / totalQuestions * 100 * 100) / 100.0;
            }
        }
        
        stats.put("practiceCount", practiceCount);
        stats.put("favoriteCount", favoriteCount);
        stats.put("errorCount", errorCount);
        stats.put("correctRate", correctRate);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getUserStudyStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<com.questionpool.entity.UserPaper> paperWrapper = new LambdaQueryWrapper<>();
        paperWrapper.eq(com.questionpool.entity.UserPaper::getUserId, userId)
                   .eq(com.questionpool.entity.UserPaper::getStatus, 1);
        long practiceCount = userPaperMapper.selectCount(paperWrapper);
        
        LambdaQueryWrapper<com.questionpool.entity.UserAnswer> answerWrapper = new LambdaQueryWrapper<>();
        answerWrapper.eq(com.questionpool.entity.UserAnswer::getUserId, userId);
        long totalQuestions = userAnswerMapper.selectCount(answerWrapper);
        
        answerWrapper = new LambdaQueryWrapper<>();
        answerWrapper.eq(com.questionpool.entity.UserAnswer::getUserId, userId)
                    .eq(com.questionpool.entity.UserAnswer::getIsCorrect, 1);
        long correctQuestions = userAnswerMapper.selectCount(answerWrapper);
        
        double correctRate = totalQuestions > 0 
            ? Math.round((double) correctQuestions / totalQuestions * 100 * 10) / 10.0 
            : 0;
        
        LambdaQueryWrapper<com.questionpool.entity.Favorite> favWrapper = new LambdaQueryWrapper<>();
        favWrapper.eq(com.questionpool.entity.Favorite::getUserId, userId);
        long favoriteCount = favoriteMapper.selectCount(favWrapper);
        
        LambdaQueryWrapper<com.questionpool.entity.ErrorBook> errWrapper = new LambdaQueryWrapper<>();
        errWrapper.eq(com.questionpool.entity.ErrorBook::getUserId, userId);
        long errorCount = errorBookMapper.selectCount(errWrapper);
        
        long masteredCount = Math.max(0, totalQuestions - errorCount);
        
        stats.put("practiceCount", practiceCount);
        stats.put("totalQuestions", totalQuestions);
        stats.put("correctQuestions", correctQuestions);
        stats.put("correctRate", correctRate);
        stats.put("favoriteCount", favoriteCount);
        stats.put("errorCount", errorCount);
        stats.put("masteredCount", masteredCount);
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getUserStudyTrend(Long userId) {
        Map<String, Object> result = new HashMap<>();
        java.util.List<String> dates = new java.util.ArrayList<>();
        java.util.List<Integer> practiceCounts = new java.util.ArrayList<>();
        java.util.List<Double> correctRates = new java.util.ArrayList<>();
        
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            java.time.LocalDate date = today.minusDays(i);
            dates.add(date.format(formatter));
            
            java.time.LocalDateTime startOfDay = date.atStartOfDay();
            java.time.LocalDateTime endOfDay = date.atTime(23, 59, 59);
            
            LambdaQueryWrapper<com.questionpool.entity.UserPaper> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(com.questionpool.entity.UserPaper::getUserId, userId)
                   .eq(com.questionpool.entity.UserPaper::getStatus, 1)
                   .ge(com.questionpool.entity.UserPaper::getSubmitTime, startOfDay)
                   .le(com.questionpool.entity.UserPaper::getSubmitTime, endOfDay);
            
            long count = userPaperMapper.selectCount(wrapper);
            practiceCounts.add((int) count);
            
            if (count > 0) {
                wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(com.questionpool.entity.UserPaper::getUserId, userId)
                       .eq(com.questionpool.entity.UserPaper::getStatus, 1)
                       .ge(com.questionpool.entity.UserPaper::getSubmitTime, startOfDay)
                       .le(com.questionpool.entity.UserPaper::getSubmitTime, endOfDay);
                
                java.util.List<com.questionpool.entity.UserPaper> papers = userPaperMapper.selectList(wrapper);
                int totalScore = 0;
                int totalFullScore = 0;
                for (com.questionpool.entity.UserPaper paper : papers) {
                    if (paper.getScore() != null) totalScore += paper.getScore();
                    if (paper.getTotalScore() != null) totalFullScore += paper.getTotalScore();
                }
                correctRates.add(totalFullScore > 0 ? Math.round((double) totalScore / totalFullScore * 100 * 10) / 10.0 : 0);
            } else {
                correctRates.add(0.0);
            }
        }
        
        result.put("dates", dates);
        result.put("practiceCounts", practiceCounts);
        result.put("correctRates", correctRates);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getUserCategoryStats(Long userId) {
        Map<String, Object> result = new HashMap<>();
        
        LambdaQueryWrapper<com.questionpool.entity.UserAnswer> answerWrapper = new LambdaQueryWrapper<>();
        answerWrapper.eq(com.questionpool.entity.UserAnswer::getUserId, userId);
        java.util.List<com.questionpool.entity.UserAnswer> answers = userAnswerMapper.selectList(answerWrapper);
        
        Map<Long, int[]> categoryStats = new HashMap<>();
        
        for (com.questionpool.entity.UserAnswer answer : answers) {
            Question question = questionMapper.selectById(answer.getQuestionId());
            if (question != null && question.getCategoryId() != null) {
                Long categoryId = question.getCategoryId();
                int[] stats = categoryStats.computeIfAbsent(categoryId, k -> new int[2]);
                stats[0]++;
                if (answer.getIsCorrect() != null && answer.getIsCorrect() == 1) {
                    stats[1]++;
                }
            }
        }
        
        java.util.List<Map<String, Object>> categoryList = new java.util.ArrayList<>();
        for (Map.Entry<Long, int[]> entry : categoryStats.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("categoryId", entry.getKey());
            
            com.questionpool.entity.Category category = categoryMapper.selectById(entry.getKey());
            item.put("categoryName", category != null ? category.getName() : "未知分类");
            item.put("total", entry.getValue()[0]);
            item.put("correct", entry.getValue()[1]);
            item.put("correctRate", entry.getValue()[0] > 0 
                ? Math.round((double) entry.getValue()[1] / entry.getValue()[0] * 100 * 10) / 10.0 
                : 0);
            categoryList.add(item);
        }
        
        categoryList.sort((a, b) -> (int) b.get("total") - (int) a.get("total"));
        
        result.put("categories", categoryList);
        
        return result;
    }
}
