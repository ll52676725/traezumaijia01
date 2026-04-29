package com.zumaiji.controller;

import com.zumaiji.common.PageResult;
import com.zumaiji.common.Result;
import com.zumaiji.common.UserContext;
import com.zumaiji.entity.Notification;
import com.zumaiji.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public Result<PageResult<Notification>> getNotifications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Boolean isRead) {
        Long userId = UserContext.getUserId();
        PageResult<Notification> result = notificationService.getNotifications(
                userId, page, pageSize, isRead);
        return Result.success(result);
    }

    @GetMapping("/{notificationId}")
    public Result<Notification> getNotificationDetail(@PathVariable Long notificationId) {
        Long userId = UserContext.getUserId();
        Notification notification = notificationService.getNotificationDetail(userId, notificationId);
        return Result.success(notification);
    }

    @PostMapping("/{notificationId}/read")
    public Result<Void> markAsRead(@PathVariable Long notificationId) {
        Long userId = UserContext.getUserId();
        notificationService.markAsRead(userId, notificationId);
        return Result.success();
    }

    @PostMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = UserContext.getUserId();
        notificationService.markAllAsRead(userId);
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadCount() {
        Long userId = UserContext.getUserId();
        int count = notificationService.getUnreadCount(userId);
        Map<String, Integer> result = new HashMap<>();
        result.put("unreadCount", count);
        return Result.success(result);
    }
}
