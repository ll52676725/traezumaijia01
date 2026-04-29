package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("post_search_fts")
public class PostSearchFts {

    @TableId(type = IdType.AUTO)
    private Long postId;

    private Long familyId;

    private String authorName;

    private String contentFts;

    private LocalDateTime updateTime;
}
