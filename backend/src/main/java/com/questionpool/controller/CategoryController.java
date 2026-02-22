package com.questionpool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questionpool.common.Result;
import com.questionpool.entity.Category;
import com.questionpool.entity.UserPaper;
import com.questionpool.service.CategoryService;
import com.questionpool.service.UserService;
import com.questionpool.mapper.UserPaperMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/category")
@CrossOrigin
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserPaperMapper userPaperMapper;
    
    @GetMapping("/tree")
    public Result<List<Category>> getCategoryTree() {
        List<Category> tree = categoryService.getCategoryTree();
        return Result.success(tree);
    }
    
    @GetMapping("/list")
    public Result<List<Category>> getCategoryList() {
        List<Category> list = categoryService.list();
        return Result.success(list);
    }
    
    @GetMapping("/stats")
    public Result<Map<String, Object>> getPublicStats() {
        Map<String, Object> stats = userService.getSystemStats();
        
        LambdaQueryWrapper<UserPaper> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPaper::getStatus, 1);
        long answerCount = userPaperMapper.selectCount(wrapper);
        stats.put("answerCount", answerCount);
        
        return Result.success(stats);
    }
    
    @PostMapping
    public Result<String> addCategory(@RequestBody Category category) {
        categoryService.save(category);
        return Result.success("添加成功");
    }
    
    @PutMapping
    public Result<String> updateCategory(@RequestBody Category category) {
        categoryService.updateById(category);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success("删除成功");
    }
}
