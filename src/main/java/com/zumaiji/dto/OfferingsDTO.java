package com.zumaiji.dto;

import lombok.Data;

import java.util.List;

@Data
public class OfferingsDTO {

    private List<OfferingItem> offeringList;

    @Data
    public static class OfferingItem {
        private String name;
        private String count;
        private String photo;
    }
}
