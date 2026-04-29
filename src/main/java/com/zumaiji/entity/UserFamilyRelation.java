package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_family_relation")
public class UserFamilyRelation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long familyId;

    private Integer role;

    private Boolean isGuardian;

    private LocalDateTime joinTime;

    private LocalDateTime auditTime;

    private Long auditBy;

    private String applyNote;

    @TableLogic(value = "1", delval = "0")
    private Integer status;
}
