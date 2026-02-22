package com.questionpool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionpool.entity.UserPaper;
import com.questionpool.vo.RankVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserPaperMapper extends BaseMapper<UserPaper> {
    List<UserPaper> selectAllWithDetails(@Param("offset") Integer offset, 
                                         @Param("size") Integer size,
                                         @Param("username") String username, 
                                         @Param("paperTitle") String paperTitle, 
                                         @Param("status") Integer status);
    
    int countAllWithDetails(@Param("username") String username, 
                            @Param("paperTitle") String paperTitle, 
                            @Param("status") Integer status);
    
    List<RankVO> selectQuestionCountRank(@Param("offset") Integer offset, @Param("size") Integer size);
    
    List<RankVO> selectCorrectRateRank(@Param("offset") Integer offset, @Param("size") Integer size);
    
    List<RankVO> selectStudyTimeRank(@Param("offset") Integer offset, @Param("size") Integer size);
    
    List<RankVO> selectAvgScoreRank(@Param("offset") Integer offset, @Param("size") Integer size);
}
