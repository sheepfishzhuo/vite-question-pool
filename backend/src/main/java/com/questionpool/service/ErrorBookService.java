package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.ErrorBook;
import java.util.List;

public interface ErrorBookService extends IService<ErrorBook> {
    void addToErrorBook(Long userId, Long questionId);
    List<Long> getErrorQuestionIds(Long userId);
    Page<ErrorBook> getUserErrorBook(Long userId, Integer current, Integer size);
    void removeFromErrorBook(Long userId, Long questionId);
    void clearAll(Long userId);
}
