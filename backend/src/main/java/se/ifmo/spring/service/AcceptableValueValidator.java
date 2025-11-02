package se.ifmo.spring.service;

import org.springframework.stereotype.Service;
import se.ifmo.spring.dto.HitRequest;
import se.ifmo.spring.exception.InvalidDataException;

import java.math.BigDecimal;
import java.util.Arrays;

@Service
public class AcceptableValueValidator {
    private final String ERROR_DATA_MESSAGE = "Данные не прошли валидацию: ";

    public void verifyData(HitRequest hitRequest) {
        BigDecimal r = new BigDecimal(hitRequest.getR());

        verifyR(r);
    }

    private void verifyR(BigDecimal r) {
        BigDecimal[] allowedRValues = {
                new BigDecimal("1"),
                new BigDecimal("2"),
                new BigDecimal("3"),
                new BigDecimal("4")
        };
        boolean isAllowed = Arrays.stream(allowedRValues)
                .anyMatch(val -> val.compareTo(r) == 0);
        if (!isAllowed) {
            throwError("r не является числом из предложенной выборки");
        }
    }

    private void throwError(String errorMessage) {
        throw new InvalidDataException("%s %s".formatted(ERROR_DATA_MESSAGE, errorMessage));
    }
}
