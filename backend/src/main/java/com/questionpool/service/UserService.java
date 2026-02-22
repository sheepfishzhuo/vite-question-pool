package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.User;
import java.util.Map;

public interface UserService extends IService<User> {
    User login(String username, String password);
    User register(String username, String password, String nickname);
    Page<User> getUserPage(Integer current, Integer size, String keyword, String role, Integer status);
    Map<String, Object> getSystemStats();
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    Map<String, Object> getUserStats(Long userId);
    Map<String, Object> getUserStudyStats(Long userId);
    Map<String, Object> getUserStudyTrend(Long userId);
    Map<String, Object> getUserCategoryStats(Long userId);
}
