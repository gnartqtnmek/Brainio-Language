package com.example.Brainio.repository;

import com.example.Brainio.entity.Course;
import com.example.Brainio.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    List<Course> findByLanguage(Language language);
    List<Course> findByLanguageAndIsActiveTrue(Language language);
    @Query("SELECT c FROM Course c WHERE c.isActive = true")
    List<Course> findByIsActiveTrue();
    
    @Query("SELECT c FROM Course c WHERE c.language = :language AND c.level = :level AND c.isActive = true")
    List<Course> findByLanguageAndLevel(@Param("language") Language language, @Param("level") Integer level);
    
    @Query("SELECT c FROM Course c WHERE c.language.code = :languageCode AND c.isActive = true")
    List<Course> findByLanguageCode(@Param("languageCode") String languageCode);
} 