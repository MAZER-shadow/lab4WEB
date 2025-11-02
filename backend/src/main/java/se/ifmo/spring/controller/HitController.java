package se.ifmo.spring.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import se.ifmo.spring.dto.HitRequest;
import se.ifmo.spring.dto.HitResponse;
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
    public ResponseEntity<Page<HitResponse>> checkHit(
            @RequestBody @Valid HitRequest hitRequest,
            @PageableDefault(
                    size = 10,
                    page = 0,
                    sort = {"timeStart", "x"},
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        hitService.checkHit(hitRequest, customUserDetails.getId());

        Page<HitResponse> response = hitService.getHits(customUserDetails.getId(), pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<HitResponse>> getHits(
            @PageableDefault(
                    size = 10,
                    page = 0,
                    sort = {"timeStart", "x"},
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails customUserDetails) {

        Page<HitResponse> response = hitService.getHits(customUserDetails.getId(), pageable);

        return ResponseEntity.ok(response);

    }

    @DeleteMapping
    public ResponseEntity<?> deleteHits(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        hitService.deleteHits(customUserDetails.getId());
        return ResponseEntity.noContent().build();
    }
}
