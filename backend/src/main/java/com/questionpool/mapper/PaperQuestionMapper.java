package com.questionpool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionpool.entity.PaperQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import java.util.List;

@Mapper
public interface PaperQuestionMapper extends BaseMapper<PaperQuestion> {
    
    @Select("SELECT pq.id, pq.paper_id, pq.question_id, pq.score, pq.sort, " +
            "q.id as q_id, q.title as q_title, q.content as q_content, q.type as q_type, " +
            "q.options as q_options, q.answer as q_answer, q.analysis as q_analysis, q.difficulty as q_difficulty " +
            "FROM paper_question pq " +
            "LEFT JOIN question q ON pq.question_id = q.id " +
            "WHERE pq.paper_id = #{paperId} AND q.deleted = 0 " +
            "ORDER BY pq.sort")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "paperId", column = "paper_id"),
        @Result(property = "questionId", column = "question_id"),
        @Result(property = "score", column = "score"),
        @Result(property = "sort", column = "sort"),
        @Result(property = "question.id", column = "q_id"),
        @Result(property = "question.title", column = "q_title"),
        @Result(property = "question.content", column = "q_content"),
        @Result(property = "question.type", column = "q_type"),
        @Result(property = "question.options", column = "q_options"),
        @Result(property = "question.answer", column = "q_answer"),
        @Result(property = "question.analysis", column = "q_analysis"),
        @Result(property = "question.difficulty", column = "q_difficulty")
    })
    List<PaperQuestion> selectByPaperId(Long paperId);
}
