package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Integer type;

    private String title;

    private String content;

    private String relatedType;

    private Long relatedId;

    private String actionUrl;

    private Boolean isRead;

    private LocalDateTime readTime;

    private LocalDateTime createTime;
}
