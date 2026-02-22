package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.Question;
import java.util.List;
import java.util.Map;

public interface QuestionService extends IService<Question> {
    Page<Question> getQuestionPage(Integer current, Integer size, String keyword, Long categoryId, String type, Integer difficulty, String examType, Integer year, String sortField, String sortOrder);
    Map<String, Object> getQuestionStats();
    void batchUpdateCategory(List<Long> ids, Long categoryId);
    void batchUpdateDifficulty(List<Long> ids, Integer difficulty);
}
