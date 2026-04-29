package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("relation")
public class Relation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private Long memberAId;

    private Long memberBId;

    private Integer relationType;

    private String relationLabel;

    private String displayTitle;

    private String relationNote;

    private Boolean isBidirectional;

    private LocalDateTime createTime;

    private Long createdBy;

    @TableLogic(value = "1", delval = "0")
    private Integer status;
}
