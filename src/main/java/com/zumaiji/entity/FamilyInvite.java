package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("family_invite")
public class FamilyInvite {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private String inviteCode;

    private Integer inviteType;

    private Long createdBy;

    private Integer useCount;

    private Integer maxUse;

    private LocalDateTime expireTime;

    private LocalDateTime createTime;

    private Integer status;
}
