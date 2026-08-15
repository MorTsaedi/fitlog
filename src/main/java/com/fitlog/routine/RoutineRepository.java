package com.fitlog.routine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoutineRepository extends JpaRepository<Routine, Long> {

    @Query("""
            select distinct r
            from Routine r
            left join fetch r.routineExercises re
            left join fetch re.exercise
            where r.user.id = :userId
            order by r.createdAt desc
            """)
    List<Routine> findAllWithExercisesByUserId(@Param("userId") Long userId);

    @Query("""
            select r
            from Routine r
            left join fetch r.routineExercises re
            left join fetch re.exercise
            where r.id = :id and r.user.id = :userId
            """)
    Optional<Routine> findWithExercisesByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
