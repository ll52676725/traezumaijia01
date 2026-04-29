package com.zumaiji.vo;

import lombok.Data;

@Data
public class CreateFamilyVO {

    private Long familyId;

    private String name;

    private String familyCode;

    private String inviteLink;

    private Long creatorId;
}
