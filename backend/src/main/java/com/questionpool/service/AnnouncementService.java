package com.questionpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.questionpool.entity.Announcement;
import java.util.List;

public interface AnnouncementService extends IService<Announcement> {
    Page<Announcement> getAnnouncementPage(Integer current, Integer size, String keyword, Integer type, Integer status);
    List<Announcement> getActiveAnnouncements();
    void publishAnnouncement(Long id);
    void unpublishAnnouncement(Long id);
}
