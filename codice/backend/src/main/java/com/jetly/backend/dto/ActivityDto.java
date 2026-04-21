package com.jetly.backend.dto;

import java.time.LocalDateTime;

public record ActivityDto(
    String type,
    String customerName,
    String jetId,
    String fromIATA,
    String toIATA,
    LocalDateTime timestamp
) {}
