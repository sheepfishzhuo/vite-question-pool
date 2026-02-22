package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.Favorite;
import java.util.List;

public interface FavoriteService extends IService<Favorite> {
    boolean toggleFavorite(Long userId, Long questionId);
    List<Long> getFavoriteQuestionIds(Long userId);
    Page<Favorite> getUserFavorites(Long userId, Integer current, Integer size);
}
