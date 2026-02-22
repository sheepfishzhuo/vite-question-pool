package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.Favorite;
import com.questionpool.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/favorite")
@CrossOrigin
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @PostMapping("/toggle")
    public Result<String> toggleFavorite(@RequestParam Long userId, @RequestParam Long questionId) {
        boolean isFavorite = favoriteService.toggleFavorite(userId, questionId);
        return Result.success(isFavorite ? "收藏成功" : "取消收藏");
    }
    
    @GetMapping("/ids")
    public Result<List<Long>> getFavoriteIds(@RequestParam Long userId) {
        List<Long> ids = favoriteService.getFavoriteQuestionIds(userId);
        return Result.success(ids);
    }
    
    @GetMapping("/page")
    public Result<Page<Favorite>> getUserFavorites(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Favorite> page = favoriteService.getUserFavorites(userId, current, size);
        return Result.success(page);
    }
    
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam Long userId, @RequestParam Long questionId) {
        List<Long> ids = favoriteService.getFavoriteQuestionIds(userId);
        return Result.success(ids.contains(questionId));
    }
}
