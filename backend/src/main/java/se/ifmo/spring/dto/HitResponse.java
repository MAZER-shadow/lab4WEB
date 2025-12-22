package se.ifmo.spring.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import se.ifmo.spring.service.serializer.SmartBigDecimalSerializer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HitResponse {
    long id;

    @JsonSerialize(using = SmartBigDecimalSerializer.class)
    private BigDecimal x;

    @JsonSerialize(using = SmartBigDecimalSerializer.class)
    private BigDecimal y;

    private int r;

    private boolean hitStatus;

    private long executionTime;

    private LocalDateTime timeStart;
}
