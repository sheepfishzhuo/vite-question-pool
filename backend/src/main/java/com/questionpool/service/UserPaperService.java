package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.UserPaper;
import java.util.Map;

public interface UserPaperService extends IService<UserPaper> {
    UserPaper startExam(Long userId, Long paperId);
    UserPaper submitExam(Long userId, Long paperId, Map<Long, String> answers);
    Page<UserPaper> getUserExamHistory(Long userId, Integer current, Integer size);
    UserPaper getExamResult(Long id, Long userId);
    Page<UserPaper> getAllExamRecords(Integer current, Integer size, String username, String paperTitle, Integer status);
    UserPaper getExamRecordDetail(Long id);
    Map<String, Object> getExamRecordsStats();
}
