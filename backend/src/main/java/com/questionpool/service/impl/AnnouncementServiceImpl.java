package com.questionpool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.questionpool.entity.Announcement;
import com.questionpool.entity.User;
import com.questionpool.mapper.AnnouncementMapper;
import com.questionpool.mapper.UserMapper;
import com.questionpool.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public Page<Announcement> getAnnouncementPage(Integer current, Integer size, String keyword, Integer type, Integer status) {
        Page<Announcement> page = new Page<>(current, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Announcement::getTitle, keyword)
                   .or()
                   .like(Announcement::getContent, keyword));
        }
        
        if (type != null) {
            wrapper.eq(Announcement::getType, type);
        }
        
        if (status != null) {
            wrapper.eq(Announcement::getStatus, status);
        }
        
        wrapper.orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getCreateTime);
        
        Page<Announcement> result = this.page(page, wrapper);
        
        result.getRecords().forEach(announcement -> {
            if (announcement.getCreatedBy() != null) {
                User user = userMapper.selectById(announcement.getCreatedBy());
                if (user != null) {
                    announcement.setCreatorName(user.getNickname() != null ? user.getNickname() : user.getUsername());
                }
            }
        });
        
        return result;
    }
    
    @Override
    public List<Announcement> getActiveAnnouncements() {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
               .orderByDesc(Announcement::getIsTop)
               .orderByDesc(Announcement::getPublishTime)
               .last("LIMIT 10");
        
        List<Announcement> announcements = this.list(wrapper);
        
        announcements.forEach(announcement -> {
            if (announcement.getCreatedBy() != null) {
                User user = userMapper.selectById(announcement.getCreatedBy());
                if (user != null) {
                    announcement.setCreatorName(user.getNickname() != null ? user.getNickname() : user.getUsername());
                }
            }
        });
        
        return announcements;
    }
    
    @Override
    public void publishAnnouncement(Long id) {
        LambdaUpdateWrapper<Announcement> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Announcement::getId, id)
                    .set(Announcement::getStatus, 1)
                    .set(Announcement::getPublishTime, LocalDateTime.now());
        this.update(updateWrapper);
    }
    
    @Override
    public void unpublishAnnouncement(Long id) {
        LambdaUpdateWrapper<Announcement> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Announcement::getId, id)
                    .set(Announcement::getStatus, 0);
        this.update(updateWrapper);
    }
}
