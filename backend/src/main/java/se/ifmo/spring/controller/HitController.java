package se.ifmo.spring.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import se.ifmo.spring.dto.HitRequest;
import se.ifmo.spring.dto.HitResponse;
import se.ifmo.spring.dto.PageResponse;
import se.ifmo.spring.security.CustomUserDetails;
import se.ifmo.spring.service.HitService;

@RestController
@RequestMapping("api/hit")
@RequiredArgsConstructor
@Validated
@SecurityRequirement(name = "Bearer Authentication")
public class HitController {

    private final HitService hitService;

    @PostMapping
    public Mono<ResponseEntity<PageResponse<HitResponse>>> checkHit(
            @RequestBody @Valid HitRequest hitRequest,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {

        return hitService.checkHit(hitRequest, customUserDetails.getId())
                .then(hitService.getHits(customUserDetails.getId(), page, size))
                .map(ResponseEntity::ok);
    }

    @GetMapping
    public Mono<ResponseEntity<PageResponse<HitResponse>>> getHits(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {

        return hitService.getHits(customUserDetails.getId(), page, size)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping
    public Mono<ResponseEntity<Void>> deleteHits(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        return hitService.deleteHits(customUserDetails.getId())
                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }
}
