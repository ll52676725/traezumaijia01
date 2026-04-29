package com.zumaiji.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class FamilyVO {

    private Long familyId;

    private String name;

    private String surname;

    private String familyCode;

    private String oldFamilyCode;

    private LocalDateTime oldCodeExpireTime;

    private String coverImage;

    private Integer memberCount;

    private Integer aliveMemberCount;

    private Integer deceasedMemberCount;

    private Long creatorId;

    private LocalDateTime createTime;

    private Integer role;

    private List<GuardianVO> guardians;

    private List<AdminVO> admins;
}

@Data
class GuardianVO {
    private Long userId;
    private String nickname;
    private String avatarUrl;
}

@Data
class AdminVO {
    private Long userId;
    private String nickname;
    private String avatarUrl;
}
