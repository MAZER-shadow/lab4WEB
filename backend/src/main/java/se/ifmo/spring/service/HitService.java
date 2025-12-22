package se.ifmo.spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import se.ifmo.spring.dto.HitRequest;
import se.ifmo.spring.dto.HitResponse;
import se.ifmo.spring.dto.PageResponse;
import se.ifmo.spring.exception.UserNotFoundException;
import se.ifmo.spring.mapper.HitMapper;
import se.ifmo.spring.model.Hit;
import se.ifmo.spring.repository.HitRepository;
import se.ifmo.spring.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HitService {
    private final UserRepository userRepository;
    private final HitRepository hitRepository;
    private final AcceptableValueValidator acceptableValueValidator;
    private final HitDetector hitDetector;
    private final HitMapper hitMapper;

    @Transactional
    public Mono<Void> checkHit(HitRequest hitRequest, Long userId) {
//        OffsetDateTime timeStart = OffsetDateTime.now();
        LocalDateTime timeStart = LocalDateTime.now();

        acceptableValueValidator.verifyData(hitRequest);
        BigDecimal y = hitRequest.getY();
        int r = hitRequest.getR();

        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Пользователь не найден")))
                .flatMapMany(user -> {
                    List<Hit> hitList = hitRequest.getXList().stream()
                            .map(x -> {
                                boolean isHit = hitDetector.identifyHit(x, y, r);
                                Duration duration = Duration.between(timeStart, LocalDateTime.now());
                                long executionTime = duration.toMillis();
                                return Hit.builder()
                                        .x(x)
                                        .y(y)
                                        .r(r)
                                        .timeStart(timeStart)
                                        .executionTime(executionTime)
                                        .hitStatus(isHit)
                                        .userId(userId)
                                        .build();
                            })
                            .toList();
                    return Flux.fromIterable(hitList);
                })
                .flatMap(hitRepository::save)
                .then();
    }

    @Transactional(readOnly = true)
    public Mono<PageResponse<HitResponse>> getHits(Long userId, int page, int size) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Пользователь не найден")))
                .flatMap(user -> {
                    long offset = (long) page * size;
                    Mono<List<HitResponse>> contentMono = hitRepository
                            .findByUserIdWithPagination(userId, size, offset)
                            .map(hitMapper::toDto)
                            .collectList();

                    Mono<Long> countMono = hitRepository.countByUserId(userId);

                    return Mono.zip(contentMono, countMono)
                            .map(tuple -> {
                                List<HitResponse> content = tuple.getT1();
                                Long totalElements = tuple.getT2();
                                int totalPages = (int) Math.ceil((double) totalElements / size);
                                return new PageResponse<>(content, page, size, totalElements, totalPages);
                            });
                });
    }

    @Transactional
    public Mono<Void> deleteHits(Long userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Пользователь не найден")))
                .flatMap(user -> hitRepository.deleteByUserId(userId));
    }
}
