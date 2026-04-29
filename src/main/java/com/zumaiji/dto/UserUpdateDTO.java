package com.zumaiji.dto;

import lombok.Data;

@Data
public class UserUpdateDTO {

    private String nickname;

    private String avatarUrl;

    private Integer gender;

    private String phone;

    private Boolean easyMode;
}
