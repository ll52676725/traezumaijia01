package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("reminder")
public class Reminder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private Long memberId;

    private Integer reminderType;

    private String lunarDate;

    private LocalDate gregorianDate;

    private String reminderText;

    private Integer advanceDays;

    private Boolean isEnabled;

    private LocalTime preferTime;

    private Boolean isLunar;

    private LocalDateTime lastTriggered;

    private LocalDateTime nextTrigger;

    private LocalDateTime createTime;

    private Long createdBy;

    @TableLogic(value = "1", delval = "0")
    private Integer status;
}
