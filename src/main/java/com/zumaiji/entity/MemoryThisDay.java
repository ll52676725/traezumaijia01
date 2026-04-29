package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("memory_this_day")
public class MemoryThisDay {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private Long userId;

    private Integer sourceType;

    private Long sourceId;

    private LocalDate targetDate;

    private String summary;

    private String coverImage;

    private Boolean isPushed;

    private LocalDateTime pushedTime;

    private LocalDateTime createTime;
}
