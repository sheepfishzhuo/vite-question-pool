package com.questionpool.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.Category;
import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> getCategoryTree();
}
