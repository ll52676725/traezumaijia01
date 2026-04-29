package com.zumaiji.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResetCodeVO {

    private String oldFamilyCode;

    private LocalDateTime oldCodeExpireTime;

    private String newFamilyCode;
}
