package com.zumaiji.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zumaiji.common.Constants;
import com.zumaiji.common.ErrorCode;
import com.zumaiji.common.PageResult;
import com.zumaiji.entity.Notification;
import com.zumaiji.exception.BusinessException;
import com.zumaiji.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_UNREAD_KEY = "user:%d:notification:unread";

    public PageResult<Notification> getNotifications(Long userId, Integer page, Integer pageSize, Boolean isRead) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);

        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead);
        }

        wrapper.orderByDesc(Notification::getIsRead)
                .orderByDesc(Notification::getCreateTime);

        Page<Notification> pageResult = notificationMapper.selectPage(new Page<>(page, pageSize), wrapper);

        return PageResult.of(pageResult.getRecords(), page, pageSize, pageResult.getTotal());
    }

    public Notification getNotificationDetail(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null || !userId.equals(notification.getUserId())) {
            throw new BusinessException(ErrorCode.NOTIFICATION_NOT_EXISTS);
        }

        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadTime(java.time.LocalDateTime.now());
            notificationMapper.updateById(notification);
            updateUnreadCount(userId);
        }

        return notification;
    }

    @Transactional
    public void markAsRead(Long userId, Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null || !userId.equals(notification.getUserId())) {
            throw new BusinessException(ErrorCode.NOTIFICATION_NOT_EXISTS);
        }

        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadTime(java.time.LocalDateTime.now());
            notificationMapper.updateById(notification);
            updateUnreadCount(userId);
        }

        log.info("标记通知已读: userId={}, notificationId={}", userId, notificationId);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        LambdaUpdateWrapper<Notification> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false)
                .set(Notification::getIsRead, true)
                .set(Notification::getReadTime, java.time.LocalDateTime.now());

        notificationMapper.update(null, wrapper);
        updateUnreadCount(userId);

        log.info("标记所有通知已读: userId={}", userId);
    }

    public int getUnreadCount(Long userId) {
        String cacheKey = String.format(REDIS_UNREAD_KEY, userId);
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return ((Number) cached).intValue();
        }

        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false);
        Long count = notificationMapper.selectCount(wrapper);
        int unreadCount = count != null ? count.intValue() : 0;

        redisTemplate.opsForValue().set(cacheKey, unreadCount, 5, TimeUnit.MINUTES);

        return unreadCount;
    }

    private void updateUnreadCount(Long userId) {
        String cacheKey = String.format(REDIS_UNREAD_KEY, userId);
        redisTemplate.delete(cacheKey);
    }
}
