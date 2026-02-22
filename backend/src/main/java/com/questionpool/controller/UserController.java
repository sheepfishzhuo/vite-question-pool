package com.questionpool.controller;

import com.questionpool.common.Result;
import com.questionpool.entity.User;
import com.questionpool.service.UserService;
import com.questionpool.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User loginUser) {
        User user = userService.login(loginUser.getUsername(), loginUser.getPassword());
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用，请联系管理员");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        user.setPassword(null);
        data.put("user", user);
        
        return Result.success("登录成功", data);
    }
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody User registerUser) {
        User user = userService.register(registerUser.getUsername(), registerUser.getPassword(), registerUser.getNickname());
        if (user != null) {
            user.setPassword(null);
            return Result.success("注册成功", user);
        }
        return Result.error("用户名已存在");
    }
    
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @PutMapping
    public Result<String> updateUser(@RequestBody User user) {
        userService.updateById(user);
        return Result.success("更新成功");
    }
    
    @PostMapping("/change-password")
    public Result<String> changePassword(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        String oldPassword = params.get("oldPassword").toString();
        String newPassword = params.get("newPassword").toString();
        
        boolean success = userService.changePassword(userId, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        }
        return Result.error("原密码错误");
    }
    
    @GetMapping("/stats/{userId}")
    public Result<Map<String, Object>> getUserStats(@PathVariable Long userId) {
        Map<String, Object> stats = userService.getUserStats(userId);
        return Result.success(stats);
    }
    
    @GetMapping("/stats/{userId}/trend")
    public Result<Map<String, Object>> getUserStudyTrend(@PathVariable Long userId) {
        Map<String, Object> trend = userService.getUserStudyTrend(userId);
        return Result.success(trend);
    }
    
    @GetMapping("/stats/{userId}/category")
    public Result<Map<String, Object>> getUserCategoryStats(@PathVariable Long userId) {
        Map<String, Object> stats = userService.getUserCategoryStats(userId);
        return Result.success(stats);
    }
}
