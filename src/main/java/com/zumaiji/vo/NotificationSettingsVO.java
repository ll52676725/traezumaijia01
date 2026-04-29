package com.zumaiji.vo;

import lombok.Data;

@Data
public class NotificationSettingsVO {

    private String reminderCycle;

    private Boolean pushEnabled;

    private Boolean thatYearEnabled;

    private String preferTime;
}
