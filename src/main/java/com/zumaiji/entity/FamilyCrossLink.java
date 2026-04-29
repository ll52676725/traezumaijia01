package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("family_cross_link")
public class FamilyCrossLink {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyAId;

    private Long memberAId;

    private Long familyBId;

    private Long memberBId;

    private Integer linkType;

    private LocalDateTime createTime;
}
