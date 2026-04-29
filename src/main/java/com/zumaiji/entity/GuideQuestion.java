package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("guide_question")
public class GuideQuestion {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String question;

    private Integer sortOrder;

    private Boolean isActive;

    private Integer rotateFrequency;

    private LocalDateTime lastUseTime;

    private Integer useCount;

    private LocalDateTime createdAt;
}
