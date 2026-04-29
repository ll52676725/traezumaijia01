package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String openid;

    private String nickname;

    private String avatarUrl;

    private Integer gender;

    @JsonIgnore
    private String phone;

    private Boolean easyMode;

    private Boolean guideCompleted;

    private String notificationSettings;

    private LocalDateTime createTime;

    private LocalDateTime lastLoginTime;

    @TableLogic(value = "1", delval = "0")
    private Integer status;

    private LocalDateTime deletedAt;
}
