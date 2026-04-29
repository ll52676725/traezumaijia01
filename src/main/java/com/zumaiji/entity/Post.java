package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("post")
public class Post {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private Long memberId;

    private Long authorId;

    private String authorName;

    private String authorAvatar;

    private Integer templateType;

    private String tags;

    private String content;

    private String images;

    private String audio;

    private Integer audioDuration;

    private String location;

    private String weather;

    private Integer temperature;

    private LocalDate eventDate;

    private Integer visibility;

    private Integer commentCount;

    private Integer likeCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic(value = "1", delval = "0")
    private Integer status;

    private LocalDateTime deletedAt;
}
