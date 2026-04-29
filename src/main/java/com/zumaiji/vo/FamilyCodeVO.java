package com.zumaiji.vo;

import lombok.Data;

@Data
public class FamilyCodeVO {

    private Long familyId;

    private String name;

    private Integer memberCount;

    private String createTime;

    private Integer status;
}
