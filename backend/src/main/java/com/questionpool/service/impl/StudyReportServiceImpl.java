package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questionpool.entity.Category;
import com.questionpool.entity.PaperQuestion;
import com.questionpool.entity.Question;
import com.questionpool.entity.UserPaper;
import com.questionpool.mapper.CategoryMapper;
import com.questionpool.mapper.PaperQuestionMapper;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.mapper.UserPaperMapper;
import com.questionpool.service.StudyReportService;
import com.questionpool.vo.StudyReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudyReportServiceImpl implements StudyReportService {
    
    @Autowired
    private UserPaperMapper userPaperMapper;
    
    @Autowired
    private PaperQuestionMapper paperQuestionMapper;
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Override
    public StudyReportVO getStudyReport(Long userId, String range) {
        StudyReportVO report = new StudyReportVO();
        
        int days = "week".equals(range) ? 7 : 30;
        LocalDateTime startDate = LocalDate.now().minusDays(days - 1).atStartOfDay();
        LocalDateTime endDate = LocalDate.now().atTime(LocalTime.MAX);
        
        LambdaQueryWrapper<UserPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPaper::getUserId, userId)
               .eq(UserPaper::getStatus, 1)
               .ge(UserPaper::getSubmitTime, startDate)
               .le(UserPaper::getSubmitTime, endDate);
        
        List<UserPaper> papers = userPaperMapper.selectList(wrapper);
        
        int totalStudyTime = papers.stream()
            .mapToInt(p -> p.getDuration() != null ? p.getDuration() : 0)
            .sum();
        report.setTotalStudyTime(totalStudyTime);
        
        int totalQuestions = 0;
        int totalCorrect = 0;
        Map<Long, Integer> categoryTotalMap = new HashMap<>();
        Map<Long, Integer> categoryCorrectMap = new HashMap<>();
        Map<String, Integer> typeTotalMap = new HashMap<>();
        Map<String, Integer> typeCorrectMap = new HashMap<>();
        
        for (UserPaper paper : papers) {
            List<PaperQuestion> paperQuestions = paperQuestionMapper.selectByPaperId(paper.getPaperId());
            
            for (PaperQuestion pq : paperQuestions) {
                Question question = questionMapper.selectById(pq.getQuestionId());
                if (question != null) {
                    totalQuestions++;
                    
                    if (question.getCategoryId() != null) {
                        categoryTotalMap.merge(question.getCategoryId(), 1, Integer::sum);
                    }
                    
                    if (question.getType() != null) {
                        typeTotalMap.merge(question.getType(), 1, Integer::sum);
                    }
                }
            }
            
            if (paper.getScore() != null) {
                totalCorrect += paper.getScore();
            }
        }
        
        report.setTotalQuestions(totalQuestions);
        
        if (totalQuestions > 0 && papers.size() > 0) {
            int totalScoreSum = papers.stream().mapToInt(p -> p.getTotalScore() != null ? p.getTotalScore() : 0).sum();
            if (totalScoreSum > 0) {
                report.setAvgCorrectRate(Math.round(totalCorrect * 100.0 / totalScoreSum * 10) / 10.0);
            } else {
                report.setAvgCorrectRate(0.0);
            }
        } else {
            report.setAvgCorrectRate(0.0);
        }
        
        LambdaQueryWrapper<UserPaper> daysWrapper = new LambdaQueryWrapper<>();
        daysWrapper.eq(UserPaper::getUserId, userId)
                   .eq(UserPaper::getStatus, 1)
                   .select(UserPaper::getSubmitTime);
        List<UserPaper> allPapers = userPaperMapper.selectList(daysWrapper);
        Set<String> studyDateSet = allPapers.stream()
            .filter(p -> p.getSubmitTime() != null)
            .map(p -> p.getSubmitTime().toLocalDate().toString())
            .collect(Collectors.toSet());
        report.setStudyDays(studyDateSet.size());
        
        List<StudyReportVO.TrendData> trendData = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            
            LambdaQueryWrapper<UserPaper> dayWrapper = new LambdaQueryWrapper<>();
            dayWrapper.eq(UserPaper::getUserId, userId)
                      .eq(UserPaper::getStatus, 1)
                      .ge(UserPaper::getSubmitTime, dayStart)
                      .le(UserPaper::getSubmitTime, dayEnd);
            List<UserPaper> dayPapers = userPaperMapper.selectList(dayWrapper);
            
            int dayQuestions = 0;
            int dayScore = 0;
            int dayTotalScore = 0;
            
            for (UserPaper p : dayPapers) {
                List<PaperQuestion> pqs = paperQuestionMapper.selectByPaperId(p.getPaperId());
                dayQuestions += pqs.size();
                dayScore += p.getScore() != null ? p.getScore() : 0;
                dayTotalScore += p.getTotalScore() != null ? p.getTotalScore() : 0;
            }
            
            StudyReportVO.TrendData td = new StudyReportVO.TrendData();
            td.setDate(date.format(formatter));
            td.setQuestionCount(dayQuestions);
            td.setCorrectRate(dayTotalScore > 0 ? Math.round(dayScore * 100.0 / dayTotalScore * 10) / 10.0 : 0.0);
            trendData.add(td);
        }
        report.setTrendData(trendData);
        
        List<StudyReportVO.TypeData> typeData = new ArrayList<>();
        Map<String, String> typeNameMap = new HashMap<>();
        typeNameMap.put("single_choice", "单选题");
        typeNameMap.put("multi_choice", "多选题");
        typeNameMap.put("true_false", "判断题");
        typeNameMap.put("essay", "简答题");
        typeNameMap.put("fill_blank", "填空题");
        
        for (Map.Entry<String, Integer> entry : typeTotalMap.entrySet()) {
            StudyReportVO.TypeData td = new StudyReportVO.TypeData();
            td.setType(entry.getKey());
            td.setTypeName(typeNameMap.getOrDefault(entry.getKey(), entry.getKey()));
            td.setTotal(entry.getValue());
            td.setCorrect(0);
            td.setCorrectRate(0.0);
            typeData.add(td);
        }
        report.setTypeData(typeData);
        
        List<StudyReportVO.CategoryData> categoryData = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : categoryTotalMap.entrySet()) {
            Category category = categoryMapper.selectById(entry.getKey());
            if (category != null) {
                StudyReportVO.CategoryData cd = new StudyReportVO.CategoryData();
                cd.setCategoryId(entry.getKey());
                cd.setCategoryName(category.getName());
                cd.setTotal(entry.getValue());
                cd.setCorrect(0);
                cd.setCorrectRate(0.0);
                categoryData.add(cd);
            }
        }
        categoryData.sort((a, b) -> Double.compare(b.getCorrectRate(), a.getCorrectRate()));
        report.setCategoryData(categoryData);
        
        List<StudyReportVO.WeakPoint> weakPoints = new ArrayList<>();
        List<StudyReportVO.CategoryData> sortedByRate = new ArrayList<>(categoryData);
        sortedByRate.sort(Comparator.comparingDouble(StudyReportVO.CategoryData::getCorrectRate));
        
        int weakCount = 0;
        for (StudyReportVO.CategoryData cd : sortedByRate) {
            if (weakCount >= 5) break;
            if (cd.getTotal() > 0) {
                StudyReportVO.WeakPoint wp = new StudyReportVO.WeakPoint();
                wp.setCategoryId(cd.getCategoryId());
                wp.setCategoryName(cd.getCategoryName());
                wp.setTotal(cd.getTotal());
                wp.setCorrect(cd.getCorrect());
                wp.setCorrectRate(cd.getCorrectRate());
                weakPoints.add(wp);
                weakCount++;
            }
        }
        report.setWeakPoints(weakPoints);
        
        return report;
    }
    
    @Override
    public List<Map<String, Object>> getTimeDistribution(Long userId) {
        LambdaQueryWrapper<UserPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPaper::getUserId, userId)
               .eq(UserPaper::getStatus, 1)
               .isNotNull(UserPaper::getStartTime);
        
        List<UserPaper> papers = userPaperMapper.selectList(wrapper);
        
        int[] timeSlots = new int[5];
        
        for (UserPaper paper : papers) {
            if (paper.getStartTime() != null) {
                int hour = paper.getStartTime().getHour();
                if (hour >= 6 && hour < 9) {
                    timeSlots[0]++;
                } else if (hour >= 9 && hour < 12) {
                    timeSlots[1]++;
                } else if (hour >= 12 && hour < 14) {
                    timeSlots[2]++;
                } else if (hour >= 14 && hour < 18) {
                    timeSlots[3]++;
                } else if (hour >= 18 && hour < 22) {
                    timeSlots[4]++;
                }
            }
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        String[] names = {"早晨 6-9点", "上午 9-12点", "中午 12-14点", "下午 14-18点", "晚上 18-22点"};
        for (int i = 0; i < 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", names[i]);
            item.put("value", timeSlots[i]);
            result.add(item);
        }
        
        return result;
    }
}
