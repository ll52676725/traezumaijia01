package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("member")
public class Member {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private Long userId;

    private String name;

    private Integer gender;

    private LocalDate birthDate;

    private LocalDate deathDate;

    private Boolean isDeceased;

    private String photos;

    private String profession;

    private String contact;

    private String residence;

    private String bio;

    private Integer generation;

    private Boolean isExternal;

    private Long externalFamilyLink;

    private String tombPhoto;

    private String tombInscription;

    private LocalDateTime createTime;

    private Long createdBy;

    private LocalDateTime updateTime;

    private Integer visibility;

    @TableLogic(value = "1", delval = "0")
    private Integer status;

    private LocalDateTime deletedAt;
}
