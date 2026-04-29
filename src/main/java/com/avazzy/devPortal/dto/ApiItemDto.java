package com.avazzy.devPortal.dto;

public record ApiItemDto(
        String system,
        String apiName,
        String url,
        int daysToExpiration
) {}

