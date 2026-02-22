package com.questionpool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionpool.entity.StudyPlanItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface StudyPlanItemMapper extends BaseMapper<StudyPlanItem> {
    
    @Select("SELECT * FROM study_plan_item WHERE plan_id = #{planId} AND deleted = 0 ORDER BY due_date ASC")
    List<StudyPlanItem> selectByPlanId(Long planId);
}
