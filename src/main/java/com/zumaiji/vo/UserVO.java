package com.zumaiji.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserVO {

    private Long userId;

    private String openid;

    private String nickname;

    private String avatarUrl;

    private Integer gender;

    private String phone;

    private Boolean easyMode;

    private Boolean guideCompleted;

    private NotificationSettingsVO notificationSettings;

    private List<UserFamilyVO> families;

    private Long currentFamilyId;
}
