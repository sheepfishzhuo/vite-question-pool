package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.ErrorBook;
import com.questionpool.entity.Question;
import com.questionpool.mapper.ErrorBookMapper;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.service.ErrorBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ErrorBookServiceImpl extends ServiceImpl<ErrorBookMapper, ErrorBook> implements ErrorBookService {
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Override
    public void addToErrorBook(Long userId, Long questionId) {
        LambdaQueryWrapper<ErrorBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorBook::getUserId, userId)
               .eq(ErrorBook::getQuestionId, questionId);
        
        ErrorBook existing = this.getOne(wrapper);
        if (existing != null) {
            existing.setErrorCount(existing.getErrorCount() + 1);
            existing.setLastErrorTime(LocalDateTime.now());
            this.updateById(existing);
        } else {
            ErrorBook errorBook = new ErrorBook();
            errorBook.setUserId(userId);
            errorBook.setQuestionId(questionId);
            errorBook.setErrorCount(1);
            errorBook.setLastErrorTime(LocalDateTime.now());
            this.save(errorBook);
        }
    }
    
    @Override
    public List<Long> getErrorQuestionIds(Long userId) {
        LambdaQueryWrapper<ErrorBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorBook::getUserId, userId);
        return this.list(wrapper).stream()
                .map(ErrorBook::getQuestionId)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<ErrorBook> getUserErrorBook(Long userId, Integer current, Integer size) {
        Page<ErrorBook> page = new Page<>(current, size);
        LambdaQueryWrapper<ErrorBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorBook::getUserId, userId)
               .orderByDesc(ErrorBook::getLastErrorTime);
        
        Page<ErrorBook> result = this.page(page, wrapper);
        result.getRecords().forEach(eb -> {
            Question question = questionMapper.selectById(eb.getQuestionId());
            eb.setQuestion(question);
        });
        
        return result;
    }
    
    @Override
    public void removeFromErrorBook(Long userId, Long questionId) {
        LambdaQueryWrapper<ErrorBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorBook::getUserId, userId)
               .eq(ErrorBook::getQuestionId, questionId);
        this.remove(wrapper);
    }
    
    @Override
    public void clearAll(Long userId) {
        LambdaQueryWrapper<ErrorBook> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ErrorBook::getUserId, userId);
        this.remove(wrapper);
    }
}
