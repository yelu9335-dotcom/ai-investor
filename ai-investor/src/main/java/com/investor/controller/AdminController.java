package com.investor.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.investor.common.Result;
import com.investor.entity.dto.PageQuery;
import com.investor.entity.po.Notification;
import com.investor.entity.po.User;
import com.investor.service.INotificationService;
import com.investor.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final IUserService userService;
    private final INotificationService notificationService;

    @GetMapping
    public Result<Page<User>> getUserList(PageQuery pageQuery) {
        Page<User> page = userService.lambdaQuery().page(new Page<>(pageQuery.getPage(), pageQuery.getSize()));
        return Result.success(page);
    }

    @DeleteMapping("/{userids}")
    public Result<Void> deleteById(@PathVariable List<Long> userids) {
        userService.removeByIds(userids);
        return Result.successMsg("删除成功");
    }

    @PutMapping("/ban")
    public Result<Void> banById(@RequestBody List<Long> userids) {
        userService.lambdaUpdate()
                .in(User::getId, userids)
                .set(User::getStatus, "BANNED")
                .update();
        return Result.successMsg("封禁成功");
    }

    @PutMapping("/unban")
    public Result<Void> unbanByIds(@RequestBody List<Long> ids) {
        userService.lambdaUpdate()
                .in(User::getId, ids)
                .ne(User::getStatus, "NORMAL")
                .set(User::getStatus, "NORMAL")
                .update();
        return Result.successMsg("解封成功");
    }

    @PostMapping("/notify")
    public Result<Void> addNotify(@RequestBody Notification notification) {
        List<User> list = userService.list();
        List<Notification> notifys = list.stream().map(vo -> {
            Notification notify = new Notification();
            notify.setUserId(vo.getId()).setTitle(notification.getTitle()).setType(notification.getType())
                    .setContent(notification.getContent());
            return notify;
        }).collect(Collectors.toList());
        notificationService.saveBatch(notifys);
        return Result.successMsg("添加成功");
    }
}
