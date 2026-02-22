package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.Paper;
import com.questionpool.entity.PaperQuestion;
import java.util.List;
import java.util.Map;

public interface PaperService extends IService<Paper> {
    Page<Paper> getPaperPage(Integer current, Integer size, String keyword, String examType);
    Paper getPaperDetail(Long id);
    Long createPaper(Paper paper, List<Long> questionIds);
    void updatePaper(Paper paper, List<Long> questionIds);
    List<PaperQuestion> getPaperQuestions(Long paperId);
    Long generatePaper(Paper paper, Map<String, Object> conditions);
}
