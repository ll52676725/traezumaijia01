package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tomb_offering")
public class TombOffering {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long eventId;

    private String offeringList;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
