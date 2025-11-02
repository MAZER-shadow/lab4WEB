package se.ifmo.spring.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "hit")
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "x",
            precision = 30,
            scale = 15,
            columnDefinition = "NUMERIC(30, 15)"
    )
    private BigDecimal x;

    @Column(
            name = "y",
            precision = 30,
            scale = 15,
            columnDefinition = "NUMERIC(30, 15)"
    )
    private BigDecimal y;

    private int r;

    private boolean hitStatus;

    private long executionTime;

    private OffsetDateTime timeStart;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
