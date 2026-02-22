package com.questionpool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionpool.entity.Question;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {
}
