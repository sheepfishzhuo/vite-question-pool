package com.questionpool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.questionpool.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
