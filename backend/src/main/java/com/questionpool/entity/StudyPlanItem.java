package com.questionpool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("study_plan_item")
public class StudyPlanItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long planId;
    private Long categoryId;
    private String categoryName;
    private Integer targetCount;
    private Integer completedCount;
    private LocalDate dueDate;
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(exist = false)
    private Double progress;
}
