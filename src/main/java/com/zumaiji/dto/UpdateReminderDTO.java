package com.zumaiji.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class UpdateReminderDTO {

    private Long memberId;

    private Integer reminderType;

    private String lunarDate;

    private LocalDate gregorianDate;

    private String reminderText;

    private Integer advanceDays;

    private Boolean isEnabled;

    private LocalTime preferTime;

    private Boolean isLunar;
}
