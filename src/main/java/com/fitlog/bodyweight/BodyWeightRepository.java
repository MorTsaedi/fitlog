package com.fitlog.bodyweight;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BodyWeightRepository extends JpaRepository<BodyWeight, Long> {

    List<BodyWeight> findAllByUserIdOrderByRecordedOnDesc(Long userId);

    Optional<BodyWeight> findByIdAndUserId(Long id, Long userId);
}
