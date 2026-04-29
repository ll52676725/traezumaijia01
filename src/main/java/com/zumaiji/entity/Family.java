package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("family")
public class Family {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String surname;

    private String familyCode;

    private String oldFamilyCode;

    private LocalDateTime oldCodeExpireTime;

    private Long creatorId;

    private String coverImage;

    private Integer memberCount;

    private Integer aliveMemberCount;

    private Integer deceasedMemberCount;

    private LocalDateTime createTime;

    @TableLogic(value = "1", delval = "2")
    private Integer status;

    private LocalDateTime deletedAt;
}
