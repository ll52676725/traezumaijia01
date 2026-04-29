package com.zumaiji.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;

    private String refreshToken;

    private Long expiresIn;

    private Long userId;

    private String openid;

    private Boolean hasFamily;

    private Boolean guideCompleted;
}
