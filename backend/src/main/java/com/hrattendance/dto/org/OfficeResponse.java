package com.hrattendance.dto.org;

import java.math.BigDecimal;

public record OfficeResponse(
        Long id, String name, String address, BigDecimal latitude, BigDecimal longitude,
        Integer radiusMeters, String status
) {
}
