package com.zumaiji.dto;

import lombok.Data;

@Data
public class NoteDTO {

    private Long memberId;

    private String content;

    private Integer visibility;
}
