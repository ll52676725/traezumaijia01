package com.zumaiji.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplyListVO {

    private Long applyId;

    private Long userId;

    private String nickname;

    private String avatarUrl;

    private String applyNote;

    private LocalDateTime applyTime;

    private LocalDateTime auditTime;

    private Integer status;
}
