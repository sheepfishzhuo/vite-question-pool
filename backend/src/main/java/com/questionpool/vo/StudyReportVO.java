package com.questionpool.vo;

import lombok.Data;
import java.util.List;

@Data
public class StudyReportVO {
    private Integer totalStudyTime;
    private Integer totalQuestions;
    private Double avgCorrectRate;
    private Integer studyDays;
    private List<TrendData> trendData;
    private List<TypeData> typeData;
    private List<CategoryData> categoryData;
    private List<WeakPoint> weakPoints;
    
    @Data
    public static class TrendData {
        private String date;
        private Integer questionCount;
        private Double correctRate;
    }
    
    @Data
    public static class TypeData {
        private String type;
        private String typeName;
        private Integer total;
        private Integer correct;
        private Double correctRate;
    }
    
    @Data
    public static class CategoryData {
        private Long categoryId;
        private String categoryName;
        private Integer total;
        private Integer correct;
        private Double correctRate;
    }
    
    @Data
    public static class WeakPoint {
        private Long categoryId;
        private String categoryName;
        private Integer total;
        private Integer correct;
        private Double correctRate;
    }
}
