package com.zumaiji.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class UpdateMemberDTO {

    private String name;

    private Integer gender;

    private LocalDate birthDate;

    private LocalDate deathDate;

    private Boolean isDeceased;

    private List<String> photos;

    private String profession;

    private String contact;

    private String residence;

    private String bio;

    private Boolean isExternal;

    private Long externalFamilyLink;

    private String tombPhoto;

    private String tombInscription;

    private Integer visibility;
}
