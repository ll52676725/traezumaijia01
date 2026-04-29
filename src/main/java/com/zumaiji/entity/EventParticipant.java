package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("event_participant")
public class EventParticipant {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long eventId;

    private Long memberId;

    private Long userId;

    private Boolean isTombObject;

    private Boolean isCreator;

    private String noteContent;

    private Integer noteVisibility;

    private LocalDateTime createTime;

    @TableLogic(value = "1", delval = "0")
    private Integer status;
}
