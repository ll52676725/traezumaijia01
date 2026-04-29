package com.zumaiji.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Data
public class CreateEventDTO {

    private Long memberId;

    private Integer eventType;

    private String title;

    private LocalDate eventDate;

    private LocalTime eventTime;

    private String location;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String description;

    private String atmosphere;

    private List<String> participantIds;

    private List<Long> tombObjectIds;

    private Integer noteMode;

    private List<String> images;

    private Map<String, String> notes;
}
