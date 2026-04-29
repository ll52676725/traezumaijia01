package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("event")
public class Event {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private Integer eventType;

    private String title;

    private LocalDate eventDate;

    private LocalTime eventTime;

    private String location;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String description;

    private String atmosphere;

    private String images;

    private String notes;

    private Integer noteMode;

    private Long creatorMemberId;

    private LocalDateTime createTime;

    private Long createdBy;

    private LocalDateTime updateTime;

    private Integer status;
}
