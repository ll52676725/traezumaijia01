package com.zumaiji.dto;

import lombok.Data;

@Data
public class AuditApplyDTO {

    private String action;

    private String rejectReason;
}
