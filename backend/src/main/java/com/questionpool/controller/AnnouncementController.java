package com.questionpool.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questionpool.common.Result;
import com.questionpool.entity.Announcement;
import com.questionpool.service.AnnouncementService;
import com.questionpool.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/announcement")
@CrossOrigin
public class AnnouncementController {
    
    @Autowired
    private AnnouncementService announcementService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/page")
    public Result<Page<Announcement>> getAnnouncementPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status) {
        Page<Announcement> page = announcementService.getAnnouncementPage(current, size, keyword, type, status);
        return Result.success(page);
    }
    
    @GetMapping("/list")
    public Result<List<Announcement>> getActiveAnnouncements() {
        List<Announcement> announcements = announcementService.getActiveAnnouncements();
        return Result.success(announcements);
    }
    
    @GetMapping("/{id}")
    public Result<Announcement> getAnnouncementById(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        return Result.success(announcement);
    }
    
    @PostMapping
    public Result<String> createAnnouncement(@RequestBody Announcement announcement, HttpServletRequest request) {
        Long userId = jwtUtil.getUserIdFromRequest(request);
        announcement.setCreatedBy(userId);
        announcement.setStatus(0);
        announcement.setIsTop(0);
        announcementService.save(announcement);
        return Result.success("创建成功");
    }
    
    @PutMapping
    public Result<String> updateAnnouncement(@RequestBody Announcement announcement) {
        announcementService.updateById(announcement);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> deleteAnnouncement(@PathVariable Long id) {
        announcementService.removeById(id);
        return Result.success("删除成功");
    }
    
    @PostMapping("/publish/{id}")
    public Result<String> publishAnnouncement(@PathVariable Long id) {
        announcementService.publishAnnouncement(id);
        return Result.success("发布成功");
    }
    
    @PostMapping("/unpublish/{id}")
    public Result<String> unpublishAnnouncement(@PathVariable Long id) {
        announcementService.unpublishAnnouncement(id);
        return Result.success("取消发布成功");
    }
    
    @PostMapping("/top/{id}")
    public Result<String> setTopAnnouncement(@PathVariable Long id, @RequestParam Integer isTop) {
        Announcement announcement = new Announcement();
        announcement.setId(id);
        announcement.setIsTop(isTop);
        announcementService.updateById(announcement);
        return Result.success(isTop == 1 ? "置顶成功" : "取消置顶成功");
    }
}
