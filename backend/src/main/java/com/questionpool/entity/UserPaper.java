package com.questionpool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("user_paper")
public class UserPaper {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private Long paperId;
    private Integer score;
    private Integer totalScore;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    private Integer duration;
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    private String userAnswers;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private Paper paper;
    
    @TableField(exist = false)
    private List<PaperQuestion> questions;
}
