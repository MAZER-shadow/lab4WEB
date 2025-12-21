package se.ifmo.spring.repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import se.ifmo.spring.model.Hit;

@Repository
public interface HitRepository extends ReactiveCrudRepository<Hit, Long> {

    Mono<Void> deleteByUserId(Long userId);

    Flux<Hit> findByUserId(Long userId);

    @Query("SELECT * FROM hit WHERE user_id = :userId ORDER BY time_start DESC, x DESC LIMIT :limit OFFSET :offset")
    Flux<Hit> findByUserIdWithPagination(Long userId, int limit, long offset);

    Mono<Long> countByUserId(Long userId);
}
