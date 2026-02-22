package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.Favorite;
import com.questionpool.entity.Question;
import com.questionpool.mapper.FavoriteMapper;
import com.questionpool.mapper.QuestionMapper;
import com.questionpool.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {
    
    @Autowired
    private QuestionMapper questionMapper;
    
    @Override
    public boolean toggleFavorite(Long userId, Long questionId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getQuestionId, questionId);
        
        Favorite existing = this.getOne(wrapper);
        if (existing != null) {
            this.removeById(existing.getId());
            return false;
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setQuestionId(questionId);
            this.save(favorite);
            return true;
        }
    }
    
    @Override
    public List<Long> getFavoriteQuestionIds(Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        return this.list(wrapper).stream()
                .map(Favorite::getQuestionId)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<Favorite> getUserFavorites(Long userId, Integer current, Integer size) {
        Page<Favorite> page = new Page<>(current, size);
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .orderByDesc(Favorite::getCreateTime);
        
        Page<Favorite> result = this.page(page, wrapper);
        result.getRecords().forEach(fav -> {
            Question question = questionMapper.selectById(fav.getQuestionId());
            fav.setQuestion(question);
        });
        
        return result;
    }
}
