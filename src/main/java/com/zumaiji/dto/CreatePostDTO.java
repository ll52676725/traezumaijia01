package com.zumaiji.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CreatePostDTO {

    private Long memberId;

    private Integer templateType;

    private List<String> tags;

    private String content;

    private List<String> images;

    private String audio;

    private Integer audioDuration;

    private String location;

    private String weather;

    private Integer temperature;

    private LocalDate eventDate;

    private Integer visibility;
}
