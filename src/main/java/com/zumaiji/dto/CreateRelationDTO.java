package com.zumaiji.dto;

import lombok.Data;

@Data
public class CreateRelationDTO {

    private Long memberAId;

    private Long memberBId;

    private Integer relationType;

    private String relationLabel;

    private String displayTitle;

    private String relationNote;

    private Boolean isBidirectional;
}
