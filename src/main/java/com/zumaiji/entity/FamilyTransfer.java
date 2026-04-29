package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("family_transfer")
public class FamilyTransfer {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private Long fromUserId;

    private Long toUserId;

    private String transferReason;

    private LocalDateTime transferTime;

    private Integer status;
}
