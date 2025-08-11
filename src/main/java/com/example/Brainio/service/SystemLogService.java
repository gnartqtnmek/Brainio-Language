package com.example.Brainio.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Brainio.entity.SystemLog;
import com.example.Brainio.repository.SystemLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SystemLogService {
    
    private final SystemLogRepository systemLogRepository;
    
    public void logInfo(String userUsername, String action, String details, String ipAddress) {
        createLog(SystemLog.LogLevel.INFO, userUsername, action, details, ipAddress);
    }
    
    public void logWarn(String userUsername, String action, String details, String ipAddress) {
        createLog(SystemLog.LogLevel.WARN, userUsername, action, details, ipAddress);
    }
    
    public void logError(String userUsername, String action, String details, String ipAddress) {
        createLog(SystemLog.LogLevel.ERROR, userUsername, action, details, ipAddress);
    }
    
    public void logDebug(String userUsername, String action, String details, String ipAddress) {
        createLog(SystemLog.LogLevel.DEBUG, userUsername, action, details, ipAddress);
    }
    
    private void createLog(SystemLog.LogLevel level, String userUsername, String action, String details, String ipAddress) {
        SystemLog log = SystemLog.builder()
                .timestamp(LocalDateTime.now())
                .level(level)
                .userUsername(userUsername)
                .action(action)
                .details(details)
                .ipAddress(ipAddress)
                .build();
        
        systemLogRepository.save(log);
    }
    
    public List<SystemLog> getAllLogs() {
        return systemLogRepository.findAllByOrderByTimestampDesc();
    }
    
    public List<SystemLog> getLogsByLevel(SystemLog.LogLevel level) {
        return systemLogRepository.findByLevelOrderByTimestampDesc(level);
    }
    
    public List<SystemLog> getLogsByDateRange(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        return systemLogRepository.findByTimestampBetweenOrderByTimestampDesc(startDateTime, endDateTime);
    }
    
    public List<SystemLog> getLogsByLevelAndDateRange(SystemLog.LogLevel level, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        return systemLogRepository.findByLevelAndTimestampBetweenOrderByTimestampDesc(level, startDateTime, endDateTime);
    }
    
    public List<SystemLog> getLogsByUserAndDateRange(String userUsername, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        return systemLogRepository.findByUserUsernameAndTimestampBetweenOrderByTimestampDesc(userUsername, startDateTime, endDateTime);
    }
    
    public void clearAllLogs() {
        systemLogRepository.deleteAll();
    }
    
    public long getTotalLogCount() {
        return systemLogRepository.count();
    }
} 