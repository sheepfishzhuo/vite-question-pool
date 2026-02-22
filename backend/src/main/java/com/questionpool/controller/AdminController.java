package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.User;
import com.questionpool.entity.UserPaper;
import com.questionpool.service.UserService;
import com.questionpool.service.UserPaperService;
import com.questionpool.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserPaperService userPaperService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    public Result<Map<String, Object>> adminLogin(@RequestBody User loginUser) {
        User user = userService.login(loginUser.getUsername(), loginUser.getPassword());
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (!"admin".equals(user.getRole())) {
            return Result.error("无管理员权限");
        }
        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        user.setPassword(null);
        data.put("user", user);
        
        return Result.success("登录成功", data);
    }
    
    @GetMapping("/users")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        Page<User> page = userService.getUserPage(current, size, keyword, role, status);
        page.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(page);
    }
    
    @PutMapping("/user/status/{id}")
    public Result<String> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userService.updateById(user);
        return Result.success(status == 1 ? "已启用" : "已禁用");
    }
    
    @DeleteMapping("/user/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success("删除成功");
    }
    
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = userService.getSystemStats();
        return Result.success(stats);
    }
    
    @GetMapping("/exam-records")
    public Result<Page<UserPaper>> getAllExamRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String paperTitle,
            @RequestParam(required = false) Integer status) {
        Page<UserPaper> page = userPaperService.getAllExamRecords(current, size, username, paperTitle, status);
        return Result.success(page);
    }
    
    @GetMapping("/exam-records/{id}")
    public Result<UserPaper> getExamRecordDetail(@PathVariable Long id) {
        UserPaper userPaper = userPaperService.getExamRecordDetail(id);
        if (userPaper == null) {
            return Result.error("记录不存在");
        }
        return Result.success(userPaper);
    }
    
    @DeleteMapping("/exam-records/{id}")
    public Result<String> deleteExamRecord(@PathVariable Long id) {
        userPaperService.removeById(id);
        return Result.success("删除成功");
    }
    
    @GetMapping("/exam-records/stats")
    public Result<Map<String, Object>> getExamRecordsStats() {
        Map<String, Object> stats = userPaperService.getExamRecordsStats();
        return Result.success(stats);
    }
    
    @GetMapping("/user/{userId}/study-stats")
    public Result<Map<String, Object>> getUserStudyStats(@PathVariable Long userId) {
        Map<String, Object> stats = userService.getUserStudyStats(userId);
        return Result.success(stats);
    }
    
    @GetMapping("/user/{userId}/study-trend")
    public Result<Map<String, Object>> getUserStudyTrend(@PathVariable Long userId) {
        Map<String, Object> trend = userService.getUserStudyTrend(userId);
        return Result.success(trend);
    }
    
    @GetMapping("/user/{userId}/category-stats")
    public Result<Map<String, Object>> getUserCategoryStats(@PathVariable Long userId) {
        Map<String, Object> stats = userService.getUserCategoryStats(userId);
        return Result.success(stats);
    }
}
