package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long familyId;

    private String targetType;

    private Long targetId;

    private String action;

    private String detail;

    private String ipAddress;

    private String userAgent;

    private LocalDateTime createdAt;
}
