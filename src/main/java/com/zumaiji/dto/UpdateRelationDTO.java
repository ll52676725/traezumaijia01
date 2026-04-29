package com.zumaiji.dto;

import lombok.Data;

@Data
public class UpdateRelationDTO {

    private String displayTitle;

    private String relationNote;

    private Boolean isBidirectional;
}
