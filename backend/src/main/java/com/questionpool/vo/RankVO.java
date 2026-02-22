package com.questionpool.vo;

import lombok.Data;

@Data
public class RankVO {
    private Integer rank;
    private Long userId;
    private String nickname;
    private String avatar;
    private Integer totalQuestions;
    private Integer correctQuestions;
    private Double correctRate;
    private Integer totalStudyTime;
    private Integer examCount;
    private Double avgScore;
}
