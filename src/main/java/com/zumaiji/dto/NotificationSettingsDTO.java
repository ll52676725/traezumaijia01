package com.zumaiji.dto;

import lombok.Data;

@Data
public class NotificationSettingsDTO {

    private String reminderCycle;

    private Boolean pushEnabled;

    private Boolean thatYearEnabled;

    private String preferTime;
}
