package se.ifmo.spring.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class HitDetector {

    public boolean identifyHit(BigDecimal x, BigDecimal y, int r) {
        BigDecimal R_BD = new BigDecimal(r);
        BigDecimal R_HALF_BD = R_BD.divide(new BigDecimal("2"), 10, RoundingMode.HALF_UP);
        BigDecimal ZERO = BigDecimal.ZERO;

        if (x.compareTo(ZERO) <= 0 &&
                x.compareTo(R_HALF_BD.negate()) >= 0 &&
                y.compareTo(ZERO) >= 0 &&
                y.compareTo(R_BD) <= 0) {
            return true;
        }

        if (x.compareTo(ZERO) <= 0 &&
                y.compareTo(ZERO) <= 0) {
            BigDecimal sum_xy = x.add(y);
            if (sum_xy.compareTo(R_HALF_BD.negate()) >= 0) {
                return true;
            }
        }

        if (x.compareTo(ZERO) >= 0 &&
                y.compareTo(ZERO) >= 0) {
            BigDecimal x_sq = x.multiply(x);
            BigDecimal y_sq = y.multiply(y);
            BigDecimal sum_sq = x_sq.add(y_sq);

            BigDecimal r_half_sq = R_HALF_BD.multiply(R_HALF_BD);

            if (sum_sq.compareTo(r_half_sq) <= 0) {
                return true;
            }
        }

        return false;
    }
}