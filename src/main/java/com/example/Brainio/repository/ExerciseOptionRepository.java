package com.example.Brainio.repository;

import com.example.Brainio.entity.Exercise;
import com.example.Brainio.entity.ExerciseOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseOptionRepository extends JpaRepository<ExerciseOption, Long> {
    
    List<ExerciseOption> findByExercise(Exercise exercise);
    List<ExerciseOption> findByExerciseOrderByOrderNumber(Exercise exercise);
    
    @Query("SELECT eo FROM ExerciseOption eo WHERE eo.exercise = :exercise AND eo.isCorrect = true")
    List<ExerciseOption> findCorrectOptionsByExercise(@Param("exercise") Exercise exercise);
    
    @Query("SELECT eo FROM ExerciseOption eo WHERE eo.exercise.id = :exerciseId ORDER BY eo.orderNumber")
    List<ExerciseOption> findByExerciseIdOrderByOrderNumber(@Param("exerciseId") Long exerciseId);
} 