package com.example.Brainio.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.Brainio.entity.SystemLog;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {
    
    List<SystemLog> findByLevelOrderByTimestampDesc(SystemLog.LogLevel level);
    
    List<SystemLog> findByUserUsernameOrderByTimestampDesc(String userUsername);
    
    @Query("SELECT l FROM SystemLog l WHERE l.timestamp BETWEEN :startDate AND :endDate ORDER BY l.timestamp DESC")
    List<SystemLog> findByTimestampBetweenOrderByTimestampDesc(@Param("startDate") LocalDateTime startDate, 
                                                             @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT l FROM SystemLog l WHERE l.level = :level AND l.timestamp BETWEEN :startDate AND :endDate ORDER BY l.timestamp DESC")
    List<SystemLog> findByLevelAndTimestampBetweenOrderByTimestampDesc(@Param("level") SystemLog.LogLevel level,
                                                                      @Param("startDate") LocalDateTime startDate,
                                                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT l FROM SystemLog l WHERE l.userUsername = :userUsername AND l.timestamp BETWEEN :startDate AND :endDate ORDER BY l.timestamp DESC")
    List<SystemLog> findByUserUsernameAndTimestampBetweenOrderByTimestampDesc(@Param("userUsername") String userUsername,
                                                                             @Param("startDate") LocalDateTime startDate,
                                                                             @Param("endDate") LocalDateTime endDate);
    
    List<SystemLog> findAllByOrderByTimestampDesc();
} 