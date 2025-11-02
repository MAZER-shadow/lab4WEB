package se.ifmo.spring.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HitRequest {

    @NotNull(message = "список x не может быть null.")
    @NotEmpty
    private List<BigDecimal> xList;

    @NotNull(message = "y не может быть null.")
    private BigDecimal y;

    @NotNull(message = "r не может быть null.")
    private int r;
}
