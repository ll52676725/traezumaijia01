package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("draft")
public class Draft {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long familyId;

    private Long memberId;

    private Integer templateType;

    private String content;

    private String images;

    private String audio;

    private Integer audioDuration;

    private String location;

    private String weather;

    private Integer temperature;

    private LocalDate eventDate;

    private String draftData;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private LocalDateTime expireTime;

    private Integer status;
}
