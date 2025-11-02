package se.ifmo.spring.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import se.ifmo.spring.model.Hit;
import se.ifmo.spring.model.User;

import java.util.List;

@Repository
public interface HitRepository extends JpaRepository<Hit, Long> {

    void deleteByUser(User user);

    Page<Hit> findByUser(User user, Pageable pageable);
}
