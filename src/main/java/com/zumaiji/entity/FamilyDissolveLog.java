package com.zumaiji.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("family_dissolve_log")
public class FamilyDissolveLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long familyId;

    private String familyName;

    private String familySurname;

    private Long dissolvedBy;

    private LocalDateTime dissolveTime;

    private String reason;

    private Integer memberCountAtDissolve;

    private Integer postCountAtDissolve;

    private Integer eventCountAtDissolve;
}
