package com.zumaiji.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Data
public class UpdateEventDTO {

    private Integer eventType;

    private String title;

    private LocalDate eventDate;

    private LocalTime eventTime;

    private String location;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String description;

    private String atmosphere;

    private List<String> images;

    private Integer noteMode;

    private Map<String, Object> notes;
}
