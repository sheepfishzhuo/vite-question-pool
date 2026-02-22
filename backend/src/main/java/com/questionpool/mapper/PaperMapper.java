package com.questionpool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionpool.entity.Paper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface PaperMapper extends BaseMapper<Paper> {
    
    @Select("SELECT p.*, u.nickname as create_user_name FROM paper p " +
            "LEFT JOIN user u ON p.create_user_id = u.id " +
            "WHERE p.deleted = 0 ORDER BY p.create_time DESC")
    List<Paper> selectPaperWithCreator();
}
