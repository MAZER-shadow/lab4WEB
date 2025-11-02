package se.ifmo.spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.ifmo.spring.dto.HitRequest;
import se.ifmo.spring.dto.HitResponse;
import se.ifmo.spring.exception.UserNotFoundException;
import se.ifmo.spring.mapper.HitMapper;
import se.ifmo.spring.model.Hit;
import se.ifmo.spring.model.User;
import se.ifmo.spring.repository.HitRepository;
import se.ifmo.spring.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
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
    public void checkHit(HitRequest hitRequest, Long userId) {
        OffsetDateTime timeStart = OffsetDateTime.now();

        acceptableValueValidator.verifyData(hitRequest);
        BigDecimal y = hitRequest.getY();
        int r = hitRequest.getR();
        List<Hit> hitList = new ArrayList<>();
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        hitRequest.getXList().forEach(x -> {
            boolean isHit = hitDetector.identifyHit(x, y, r);
            Duration duration =  Duration.between(timeStart, OffsetDateTime.now());
            long executionTime = duration.toMillis();
            Hit hit = Hit.builder()
                    .x(x)
                    .y(y)
                    .r(r)
                    .timeStart(timeStart)
                    .executionTime(executionTime)
                    .hitStatus(isHit)
                    .user(user)
                    .build();
            hitList.add(hit);

        });

        hitRepository.saveAll(hitList);
    }

    @Transactional
    public Page<HitResponse> getHits(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
        Page<Hit> hits = hitRepository.findByUser(user, pageable);
        return hits.map(hitMapper::toDto);
    }

    @Transactional
    public void deleteHits(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));
        hitRepository.deleteByUser(user);
    }
}
