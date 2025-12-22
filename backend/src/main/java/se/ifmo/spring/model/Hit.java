package se.ifmo.spring.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Table("hit")
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hit {
    @Id
    private Long id;

    @Column("x")
    private BigDecimal x;

    @Column("y")
    private BigDecimal y;

    @Column("r")
    private int r;

    @Column("hit_status")
    private boolean hitStatus;

    @Column("execution_time")
    private long executionTime;

    @Column("time_start")
    private LocalDateTime timeStart;

    @Column("user_id")
    private Long userId;
}
