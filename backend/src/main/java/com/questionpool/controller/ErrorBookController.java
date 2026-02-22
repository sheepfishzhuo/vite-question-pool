package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.ErrorBook;
import com.questionpool.service.ErrorBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/error-book")
@CrossOrigin
public class ErrorBookController {
    
    @Autowired
    private ErrorBookService errorBookService;
    
    @PostMapping("/add")
    public Result<String> addToErrorBook(@RequestParam Long userId, @RequestParam Long questionId) {
        errorBookService.addToErrorBook(userId, questionId);
        return Result.success("已加入错题本");
    }
    
    @GetMapping("/ids")
    public Result<List<Long>> getErrorQuestionIds(@RequestParam Long userId) {
        List<Long> ids = errorBookService.getErrorQuestionIds(userId);
        return Result.success(ids);
    }
    
    @GetMapping("/page")
    public Result<Page<ErrorBook>> getUserErrorBook(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ErrorBook> page = errorBookService.getUserErrorBook(userId, current, size);
        return Result.success(page);
    }
    
    @DeleteMapping("/remove")
    public Result<String> removeFromErrorBook(@RequestParam Long userId, @RequestParam Long questionId) {
        errorBookService.removeFromErrorBook(userId, questionId);
        return Result.success("已从错题本移除");
    }
    
    @DeleteMapping("/clear")
    public Result<String> clearAll(@RequestParam Long userId) {
        errorBookService.clearAll(userId);
        return Result.success("已清空错题本");
    }
}
