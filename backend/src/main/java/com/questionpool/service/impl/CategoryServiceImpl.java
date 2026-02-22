package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.Category;
import com.questionpool.mapper.CategoryMapper;
import com.questionpool.service.CategoryService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    
    @Override
    public List<Category> getCategoryTree() {
        List<Category> allCategories = this.list(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        
        List<Category> rootCategories = allCategories.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());
        
        buildTree(rootCategories, allCategories);
        
        return rootCategories;
    }
    
    private void buildTree(List<Category> parents, List<Category> allCategories) {
        parents.forEach(parent -> {
            List<Category> children = allCategories.stream()
                    .filter(c -> parent.getId().equals(c.getParentId()))
                    .collect(Collectors.toList());
            if (!children.isEmpty()) {
                buildTree(children, allCategories);
            }
        });
    }
}
