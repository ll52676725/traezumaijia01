package com.zumaiji.vo;

import lombok.Data;

@Data
public class UserFamilyVO {

    private Long familyId;

    private String familyName;

    private String familyCode;

    private Integer role;

    private Integer memberCount;

    private String coverImage;

    private Boolean isDefault;
}
