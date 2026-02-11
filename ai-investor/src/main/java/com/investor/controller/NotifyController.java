package com.investor.controller;

import com.investor.common.Result;
import com.investor.common.UserContents;
import com.investor.entity.dto.PageQuery;
import com.investor.entity.po.Notification;
import com.investor.service.INotificationService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notify")
@RequiredArgsConstructor
public class NotifyController {

    private final INotificationService notificationService;

    @GetMapping
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<Notification>> list(PageQuery pageQuery,
            String type) {
        Long userId = UserContents.getUserId();
        Page<Notification> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageQuery.getPage(),
                pageQuery.getSize());
        Page<Notification> page2 = notificationService.lambdaQuery()
                .eq(Notification::getUserId, userId)
                .and(StringUtils.isNotBlank(type), wrapper -> wrapper.eq(Notification::getType, type)
                        .or()
                        .eq(Notification::getType, "Trade") // 兼容老数据
                )
                .orderByDesc(Notification::getCreateTime)
                .page(page);

        return Result.success(page2);
    }

    @PutMapping("/{id}")
    public Result<Notification> save(@PathVariable Long id) {
        Notification notification = notificationService.getById(id);
        if (notification != null) {
            notification.setIsRead(1);
            notificationService.updateById(notification);
        }
        return Result.success(notification);
    }

    @PutMapping("/read-all")
    public Result<Void> readAll() {
        Long userId = UserContents.getUserId();
        notificationService.lambdaUpdate()
                .set(Notification::getIsRead, 1)
                .eq(Notification::getIsRead, 0)
                .eq(Notification::getUserId, userId)
                .update();
        return Result.successMsg("全部已读");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        notificationService.removeById(id);
        return Result.successMsg("删除成功");
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount() {
        Long userId = UserContents.getUserId();
        Long count = notificationService.lambdaQuery()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
                .count();
        return Result.success(count);
    }
}